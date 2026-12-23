package com.foundrytrails;

import android.app.Activity;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private FactoryView factoryView;
    private TextView status;
    private int nextMachine = 0;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);

        FrameLayout root = new FrameLayout(this);
        factoryView = new FactoryView();
        root.addView(factoryView);

        status = new TextView(this);
        status.setText("FOUNDRY TRAILS  •  Alloy: 0 / 10\nLeft drag: move  •  Right drag: camera");
        status.setTextColor(0xFFF8FAFC);
        status.setTextSize(14);
        status.setPadding(28, 22, 28, 22);
        status.setBackgroundColor(0x990F172A);
        FrameLayout.LayoutParams statusParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.LEFT);
        root.addView(status, statusParams);

        Button build = new Button(this);
        build.setText("BUILD");
        build.setOnClickListener(v -> {
            String[] names = {"Extractor", "Conveyor", "Smelter", "Storage"};
            int type = nextMachine++ % names.length;
            factoryView.queueEvent(() -> factoryView.renderer.placeMachine(type));
            status.setText("Placed " + names[type] + "\nLeft drag: move  •  Right drag: camera");
        });
        FrameLayout.LayoutParams buildParams = new FrameLayout.LayoutParams(210, 110, Gravity.BOTTOM | Gravity.RIGHT);
        buildParams.setMargins(0, 0, 28, 24);
        root.addView(build, buildParams);
        setContentView(root);
    }

    @Override public void onResume() { super.onResume(); factoryView.onResume(); }
    @Override public void onPause() { factoryView.onPause(); super.onPause(); }

    private class FactoryView extends GLSurfaceView {
        final FactoryRenderer renderer;
        float downX, downY;
        boolean moving;

        FactoryView() {
            super(MainActivity.this);
            setEGLContextClientVersion(2);
            renderer = new FactoryRenderer();
            setRenderer(renderer);
            setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            float x = e.getX(), y = e.getY();
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                downX = x; downY = y; moving = x < getWidth() * .48f;
                return true;
            }
            if (e.getAction() == MotionEvent.ACTION_MOVE) {
                float dx = x - downX, dy = y - downY;
                if (moving) renderer.setMove(dx / 140f, dy / 140f);
                else renderer.orbit(dx * .35f, dy * .22f);
                downX = x; downY = y;
                return true;
            }
            if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) {
                renderer.setMove(0, 0);
                return true;
            }
            return true;
        }
    }

    private static class FactoryRenderer implements GLSurfaceView.Renderer {
        private static final String VERTEX = "uniform mat4 uMvp; attribute vec3 aPosition; void main(){ gl_Position = uMvp * vec4(aPosition, 1.0); }";
        private static final String FRAGMENT = "precision mediump float; uniform vec4 uColor; void main(){ gl_FragColor = uColor; }";
        private final float[] projection = new float[16], view = new float[16], model = new float[16], mvp = new float[16];
        private final List<Machine> machines = new ArrayList<>();
        private int program, position, mvpHandle, colorHandle;
        private float playerX = 0, playerZ = 3.5f, yaw = 180, pitch = 23, moveX, moveY;
        private long lastFrame;

        private static final float[] CUBE = {
                -1,-1, 1,  1,-1, 1,  1, 1, 1,  -1,-1, 1,  1, 1, 1, -1, 1, 1,
                 1,-1,-1, -1,-1,-1, -1, 1,-1,   1,-1,-1, -1, 1,-1,  1, 1,-1,
                -1,-1,-1, -1,-1, 1, -1, 1, 1,  -1,-1,-1, -1, 1, 1, -1, 1,-1,
                 1,-1, 1,  1,-1,-1,  1, 1,-1,   1,-1, 1,  1, 1,-1,  1, 1, 1,
                -1, 1, 1,  1, 1, 1,  1, 1,-1,  -1, 1, 1,  1, 1,-1, -1, 1,-1,
                -1,-1,-1,  1,-1,-1,  1,-1, 1,  -1,-1,-1,  1,-1, 1, -1,-1, 1
        };
        private FloatBuffer cube;

        FactoryRenderer() {
            cube = ByteBuffer.allocateDirect(CUBE.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
            cube.put(CUBE).position(0);
            machines.add(new Machine(-3, 0, 0));
            machines.add(new Machine(-1, 0, 1));
            machines.add(new Machine(1, 0, 2));
            machines.add(new Machine(3, 0, 3));
        }

        @Override public void onSurfaceCreated(javax.microedition.khronos.opengles.GL10 gl, javax.microedition.khronos.egl.EGLConfig config) {
            GLES20.glClearColor(.05f, .10f, .15f, 1f);
            GLES20.glEnable(GLES20.GL_DEPTH_TEST);
            program = link(VERTEX, FRAGMENT);
            position = GLES20.glGetAttribLocation(program, "aPosition");
            mvpHandle = GLES20.glGetUniformLocation(program, "uMvp");
            colorHandle = GLES20.glGetUniformLocation(program, "uColor");
            lastFrame = System.nanoTime();
        }

        @Override public void onSurfaceChanged(javax.microedition.khronos.opengles.GL10 gl, int width, int height) {
            GLES20.glViewport(0, 0, width, height);
            Matrix.perspectiveM(projection, 0, 58, (float) width / height, .1f, 80f);
        }

        @Override public void onDrawFrame(javax.microedition.khronos.opengles.GL10 gl) {
            long now = System.nanoTime();
            float dt = Math.min(.05f, (now - lastFrame) / 1_000_000_000f);
            lastFrame = now;
            float radians = (float)Math.toRadians(yaw);
            playerX += ((float)Math.sin(radians) * -moveY + (float)Math.cos(radians) * moveX) * dt * 4f;
            playerZ += ((float)Math.cos(radians) * -moveY - (float)Math.sin(radians) * moveX) * dt * 4f;
            playerX = Math.max(-8, Math.min(8, playerX)); playerZ = Math.max(-8, Math.min(8, playerZ));

            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
            float camDistance = 8f;
            float eyeX = playerX + (float)Math.sin(radians) * camDistance;
            float eyeZ = playerZ + (float)Math.cos(radians) * camDistance;
            float eyeY = 3.2f + pitch * .055f;
            Matrix.setLookAtM(view, 0, eyeX, eyeY, eyeZ, playerX, .45f, playerZ, 0, 1, 0);
            GLES20.glUseProgram(program);

            drawBox(0, -.35f, 0, 9.5f, .25f, 9.5f, .12f, .20f, .25f, 1);
            drawBox(playerX, .35f, playerZ, .28f, .70f, .28f, .20f, .80f, 1f, 1);
            for (Machine machine : machines) drawMachine(machine);
        }

        private void drawMachine(Machine m) {
            float r=.7f,g=.7f,b=.7f;
            if (m.type == 0) { r=.16f; g=.75f; b=.43f; }
            if (m.type == 1) { r=.95f; g=.55f; b=.18f; }
            if (m.type == 2) { r=.90f; g=.25f; b=.20f; }
            if (m.type == 3) { r=.38f; g=.52f; b=.95f; }
            drawBox(m.x, .45f, m.z, .75f, .75f, .75f, r,g,b,1);
            if (m.type == 1) drawBox(m.x, 1.10f, m.z, .95f, .10f, .35f, r,g,b,1);
        }

        private void drawBox(float x,float y,float z,float sx,float sy,float sz,float r,float g,float b,float a) {
            Matrix.setIdentityM(model, 0);
            Matrix.translateM(model, 0, x, y, z);
            Matrix.scaleM(model, 0, sx, sy, sz);
            Matrix.multiplyMM(mvp, 0, view, 0, model, 0);
            Matrix.multiplyMM(mvp, 0, projection, 0, mvp, 0);
            GLES20.glUniformMatrix4fv(mvpHandle, 1, false, mvp, 0);
            GLES20.glUniform4f(colorHandle, r,g,b,a);
            GLES20.glEnableVertexAttribArray(position);
            GLES20.glVertexAttribPointer(position, 3, GLES20.GL_FLOAT, false, 0, cube);
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 36);
            GLES20.glDisableVertexAttribArray(position);
        }

        void setMove(float x, float y) { moveX = Math.max(-1, Math.min(1, x)); moveY = Math.max(-1, Math.min(1, y)); }
        void orbit(float dx, float dy) { yaw += dx; pitch = Math.max(8, Math.min(48, pitch + dy)); }
        void placeMachine(int type) {
            float rad = (float)Math.toRadians(yaw);
            float x = Math.round(playerX - (float)Math.sin(rad) * 2f);
            float z = Math.round(playerZ - (float)Math.cos(rad) * 2f);
            machines.add(new Machine(Math.max(-8, Math.min(8, x)), Math.max(-8, Math.min(8, z)), type));
        }

        private int link(String vertex, String fragment) {
            int vs = shader(GLES20.GL_VERTEX_SHADER, vertex), fs = shader(GLES20.GL_FRAGMENT_SHADER, fragment);
            int p = GLES20.glCreateProgram(); GLES20.glAttachShader(p, vs); GLES20.glAttachShader(p, fs); GLES20.glLinkProgram(p); return p;
        }
        private int shader(int type, String source) {
            int shader = GLES20.glCreateShader(type); GLES20.glShaderSource(shader, source); GLES20.glCompileShader(shader); return shader;
        }
        private static class Machine { final float x,z; final int type; Machine(float x,float z,int type){this.x=x;this.z=z;this.type=type;} }
    }
}

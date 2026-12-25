package com.jeremykenedy.pipefoundry;

import static android.opengl.GLES20.*;

import android.content.Context;
import android.opengl.GLSurfaceView;
import java.io.*;
import java.nio.*;
import java.util.Random;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

final class FoundryRenderer implements GLSurfaceView.Renderer {
  private final Context context;
  private final FoundryOptions options;
  volatile double seconds;
  private int program, timeLocation, metal, stage;
  private FloatBuffer vertices;

  FoundryRenderer(Context context, FoundryOptions options) {
    this.context = context;
    this.options = options;
  }

  private int shader(int type, String file) {
    try (InputStream stream = context.getAssets().open(file)) {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      byte[] chunk = new byte[4096];
      for (int n; (n = stream.read(chunk)) != -1; ) bytes.write(chunk, 0, n);
      int shader = glCreateShader(type);
      glShaderSource(shader, bytes.toString("UTF-8"));
      glCompileShader(shader);
      int[] status = new int[1];
      glGetShaderiv(shader, GL_COMPILE_STATUS, status, 0);
      if (status[0] == 0) throw new IllegalStateException(file + " " + glGetShaderInfoLog(shader));
      return shader;
    } catch (IOException e) {
      throw new IllegalStateException(file, e);
    }
  }

  private int link(String fragment) {
    int p = glCreateProgram();
    int vs = shader(GL_VERTEX_SHADER, "scene.vert"), fs = shader(GL_FRAGMENT_SHADER, fragment);
    glAttachShader(p, vs);
    glAttachShader(p, fs);
    glBindAttribLocation(p, 0, "position");
    glBindAttribLocation(p, 1, "normal");
    glBindAttribLocation(p, 2, "detail");
    glLinkProgram(p);
    glDeleteShader(vs);
    glDeleteShader(fs);
    int[] status = new int[1];
    glGetProgramiv(p, GL_LINK_STATUS, status, 0);
    if (status[0] == 0) throw new IllegalStateException(glGetProgramInfoLog(p));
    glUseProgram(p);
    glUniform1f(glGetUniformLocation(p, "lighting"), options.brightness);
    glUniform1f(glGetUniformLocation(p, "drift"), options.drift ? 1 : 0);
    return p;
  }

  private Tube[] tubes;
  private ShortBuffer indices;
  private final float[][] finishes = {
    {.96f, .47f, .22f},
    {.57f, .81f, .94f},
    {.93f, .69f, .32f},
    {.25f, .66f, .63f},
    {.83f, .43f, .33f},
    {.72f, .72f, .77f}
  };
  private final float[][] enamel = {
    {.98f, .14f, .12f}, {.07f, .47f, 1f}, {1, .63f, .025f}, {.09f, .84f, .54f}, {.63f, .19f, .92f}
  };
  private final float[] chrome = {.82f, .86f, .91f};

  @Override
  public void onSurfaceCreated(GL10 gl, EGLConfig config) {
    program = link("scene.frag");
    metal = glGetUniformLocation(program, "metal");
    timeLocation = glGetUniformLocation(program, "time");
    stage = glGetUniformLocation(program, "stage");
    glUniform1f(glGetUniformLocation(program, "paint"), options.palette == 2 ? 1 : 0);
    int[][] routes = Routes.create(options.pipes, new Random());
    tubes = new Tube[routes.length];
    int max = 0;
    for (int i = 0; i < tubes.length; i++) {
      tubes[i] = new Tube(routes[i], options);
      max = Math.max(max, tubes[i].rings());
    }
    int sides = Tube.SIDES;
    vertices =
        ByteBuffer.allocateDirect(max * sides * Tube.STRIDE * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer();
    indices =
        ByteBuffer.allocateDirect((max - 1) * sides * 12)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer();
    for (int i = 0; i < max - 1; i++) {
      for (int j = 0; j < sides; j++) {
        int a = i * sides + j, b = i * sides + (j + 1) % sides;
        indices.put((short) a).put((short) b).put((short) (a + sides));
        indices.put((short) b).put((short) (b + sides)).put((short) (a + sides));
      }
    }
    indices.flip();
    glEnableVertexAttribArray(0);
  }

  @Override
  public void onSurfaceChanged(GL10 gl, int width, int height) {
    glViewport(0, 0, width, height);
    glUniform1f(glGetUniformLocation(program, "aspect"), width / (float) height);
  }

  @Override
  public void onDrawFrame(GL10 gl) {
    glClear(GL_DEPTH_BUFFER_BIT | GL_COLOR_BUFFER_BIT);
    glUniform1f(timeLocation, (float) seconds);
    glDisable(GL_DEPTH_TEST);
    glDisable(GL_CULL_FACE);
    glDisableVertexAttribArray(1);
    glDisableVertexAttribArray(2);
    glUniform1f(stage, 1);
    vertices.clear();
    vertices.put(-1).put(-1).put(3).put(-1).put(-1).put(3).flip();
    glVertexAttribPointer(0, 2, GL_FLOAT, false, 0, vertices);
    glDrawArrays(GL_TRIANGLES, 0, 3);
    glEnable(GL_DEPTH_TEST);
    glEnable(GL_CULL_FACE);
    glEnableVertexAttribArray(1);
    glEnableVertexAttribArray(2);
    glUniform1f(stage, 0);
    int bytes = Tube.STRIDE * 4;
    for (int i = 0; i < tubes.length; i++) {
      float[] tint =
          options.palette == 2
              ? enamel[i % enamel.length]
              : options.palette == 1 ? chrome : finishes[i % finishes.length];
      glUniform3fv(metal, 1, tint, 0);
      vertices.clear();
      tubes[i].write(vertices, seconds * options.speed * (.91f + .13f * (i % 5)));
      vertices.flip();
      glVertexAttribPointer(0, 3, GL_FLOAT, false, bytes, vertices);
      vertices.position(3);
      glVertexAttribPointer(1, 3, GL_FLOAT, false, bytes, vertices);
      vertices.position(6);
      glVertexAttribPointer(2, 2, GL_FLOAT, false, bytes, vertices);
      glDrawElements(
          GL_TRIANGLES, (tubes[i].rings() - 1) * Tube.SIDES * 6, GL_UNSIGNED_SHORT, indices);
    }
  }
}

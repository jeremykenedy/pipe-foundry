package com.jeremykenedy.pipefoundry;

import java.nio.FloatBuffer;

/** Move a rounded, sleeved section along a closed route, carrying a frame around each bend. */
final class Tube {
  static final int SIDES = 16;
  static final int STRIDE = 8;
  private static final int STEPS = 8;
  private static final float[] COS = new float[SIDES], SIN = new float[SIDES];

  static {
    for (int i = 0; i < SIDES; i++) {
      COS[i] = (float) Math.cos(2 * Math.PI * i / SIDES);
      SIN[i] = (float) Math.sin(2 * Math.PI * i / SIDES);
    }
  }

  private final int[] path;
  private final float[] distance, scale, slope, trim;
  private final float[] ring = new float[SIDES * STRIDE];
  private final float radius;
  private float ux, uy, uz;

  Tube(int[] path, FoundryOptions o) {
    this.path = path;
    radius = o.radius;
    int n = (int) (path.length * STEPS * .68f);
    int size = n + 1 + 14;
    distance = new float[size];
    scale = new float[size];
    slope = new float[size];
    trim = new float[size];
    for (int i = 0; i <= n; i++) {
      float d = i / (float) STEPS;
      int j = i + 7;
      distance[j] = d + .29f;
      float r = Math.abs((d + .125f) % 3f - 1.5f);
      scale[j] = 1;
      if (o.fittings && i > 2 && n - i > 2 && r < .26f) {
        scale[j] = r < .13f ? 1.18f : 1.025f;
        slope[j] = r < .13f ? 0 : Math.signum((d + .125f) % 3f - 1.5f) * .5f;
        trim[j] = r < .05f ? 2 : 1;
      }
    }
    float end = distance[n + 7] + .29f;
    float[] axial = {0, 0, .005f, .03f, .105f, .135f, .155f};
    float[] widths = {0, .7f, 1.05f, 1.17f, 1.17f, 1, 1};
    float[] normal = {1, 1, .85f, .2f, 0, -.6f, 0};
    for (int i = 0; i < 7; i++) {
      int j = size - 1 - i;
      distance[i] = axial[i];
      distance[j] = end - axial[i];
      scale[i] = scale[j] = widths[i];
      slope[i] = -normal[i];
      slope[j] = normal[i];
      trim[i] = trim[j] = i < 2 ? 3 : 1;
    }
  }

  int rings() {
    return distance.length;
  }

  void write(FloatBuffer buffer, double distanceTravelled) {
    float travel = (float) (distanceTravelled % path.length);
    ux = 0;
    uy = 1;
    uz = 0;
    for (int i = 0; i < distance.length; i++) {
      float d = travel + distance[i];
      int cell = (int) d, j = cell % path.length;
      int here = path[j],
          in = here - path[(j + path.length - 1) % path.length],
          out = path[(j + 1) % path.length] - here;
      float t = d - cell;
      float a = -.5f * (1 - t) * (1 - t), b = .5f * t * t;
      float ix = in % 32, iy = (in / 32) % 32, iz = in / 1024;
      float ox = out % 32, oy = (out / 32) % 32, oz = out / 1024;
      float x = here % 32 - 8 + ix * a + ox * b,
          y = (here / 32) % 32 - 5 + iy * a + oy * b,
          z = here / 1024 - 3 + iz * a + oz * b;
      float dx = ix + (ox - ix) * t, dy = iy + (oy - iy) * t, dz = iz + (oz - iz) * t;
      float inv = 1 / (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
      dx *= inv;
      dy *= inv;
      dz *= inv;
      if (i == 0 && Math.abs(dy) > .85f) {
        ux = 1;
        uy = 0;
      }
      float vx = dy * uz - dz * uy, vy = dz * ux - dx * uz, vz = dx * uy - dy * ux;
      inv = 1 / (float) Math.sqrt(vx * vx + vy * vy + vz * vz);
      vx *= inv;
      vy *= inv;
      vz *= inv;
      ux = vy * dz - vz * dy;
      uy = vz * dx - vx * dz;
      uz = vx * dy - vy * dx;
      float radial = (float) Math.sqrt(1 - slope[i] * slope[i]);
      for (int side = 0; side < SIDES; side++) {
        float nx = ux * COS[side] + vx * SIN[side],
            ny = uy * COS[side] + vy * SIN[side],
            nz = uz * COS[side] + vz * SIN[side];
        float r = radius * scale[i];
        int index = side * STRIDE;
        ring[index] = x + r * nx;
        ring[index + 1] = y + r * ny;
        ring[index + 2] = z + r * nz;
        ring[index + 3] = nx * radial + slope[i] * dx;
        ring[index + 4] = ny * radial + slope[i] * dy;
        ring[index + 5] = nz * radial + slope[i] * dz;
        ring[index + 6] = distance[i];
        ring[index + 7] = trim[i];
      }
      buffer.put(ring);
    }
  }
}

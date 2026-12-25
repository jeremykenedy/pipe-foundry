package com.jeremykenedy.pipefoundry;

import java.util.Arrays;
import java.util.Random;

public final class FoundryTest {
  private static void check(boolean condition) {
    if (!condition) throw new AssertionError();
  }

  public static void main(String[] args) {
    String[] values = new String[FoundryOptions.SCHEMA.length];
    for (int row = 0; row < values.length; row++) values[row] = FoundryOptions.SCHEMA[row][2];
    FoundryOptions defaults = new FoundryOptions(values, new Random(1), false);
    check(
        defaults.palette == 0
            && defaults.pipes == 4
            && defaults.speed == 1
            && defaults.brightness == 1);
    check(!FoundryOptions.supported(null, "random"));
    check(!FoundryOptions.supported("palette", null));
    check(!FoundryOptions.supported("palette", "invalid"));
    check(!FoundryOptions.supported("randomize_all", "random"));
    check(FoundryOptions.supported("randomize_all", "true"));
    check(FoundryOptions.supported("randomize_all", "false"));
    for (int row = 0; row < values.length; row++) {
      String[] spec = FoundryOptions.SCHEMA[row];
      check(FoundryOptions.row(spec[0]) == row);
      for (int option = 3; option < spec.length; option++) {
        values[row] = spec[option];
        check(FoundryOptions.supported(spec[0], values[row]));
        FoundryOptions resolved = new FoundryOptions(values, new Random(1), false);
        check(resolved.speed > 0 && resolved.brightness > 0);
      }
      values[row] = null;
      FoundryOptions fallback = new FoundryOptions(values, new Random(1), false);
      check(fallback.speed > 0);
      values[row] = spec[2];
      check(FoundryOptions.supported(spec[0], "random"));
    }
    Arrays.fill(values, "random");

    values[6] = "on";
    values[5] = FoundryOptions.SCHEMA[5][4];
    FoundryOptions custom = new FoundryOptions(values, new Random(0), false);
    check(custom.fittings && !custom.drift);
    values[6] = "off";
    values[5] = FoundryOptions.SCHEMA[5][3];
    custom = new FoundryOptions(values, new Random(0), false);
    check(!custom.fittings && custom.drift);
    for (int i = 1; i <= 12; i++) {
      values[1] = Integer.toString(i);
      check(new FoundryOptions(values, new Random(0), false).pipes == i);
    }
    check(!FoundryOptions.supported("pipes", "0") && !FoundryOptions.supported("pipes", "13"));
    values[1] = "random";
    boolean slow = false, fast = false;
    for (int seed = 0; seed < 100; seed++) {
      FoundryOptions opts = new FoundryOptions(values, new Random(seed * 73), seed % 2 == 0);
      check(opts.palette >= 0 && opts.palette <= 2 && opts.pipes >= 1 && opts.pipes <= 12);
      slow |= opts.speed < 1;
      fast |= opts.speed > 1;
    }
    check(slow && fast);
    checkGeometry();
    values[0] = "invalid";
    check(new FoundryOptions(values, new Random(5), false).palette == 0);
  }

  private static void checkGeometry() {
    Random random = new Random(113);
    java.nio.FloatBuffer buffer = java.nio.FloatBuffer.allocate(160000);
    for (int n = 1; n <= 12; n++) {
      String[] values = new String[FoundryOptions.SCHEMA.length];
      values[1] = Integer.toString(n);
      values[6] = n % 2 == 0 ? "on" : "off";
      FoundryOptions options = new FoundryOptions(values, random, false);
      for (int run = 0; run < 32; run++) {
        boolean[] seen = new boolean[7 * 1024];
        int[][] paths = Routes.create(options.pipes, random);
        check(paths.length == n);
        for (int[] path : paths) {
          for (int k = 0; k < path.length; k++) {
            int cell = path[k], step = Math.abs(cell - path[(k + 1) % path.length]);
            check(!seen[cell] && (step == 1 || step == 32 || step == 1024));
            seen[cell] = true;
          }
          if (run > 2) continue;
          Tube tube = new Tube(path, options);
          buffer.clear();
          tube.write(buffer, run * 13.378f);
          check(buffer.position() == tube.rings() * Tube.SIDES * Tube.STRIDE);
          for (int k = 0; k < buffer.position(); k += Tube.STRIDE) {
            float x = buffer.get(k + 3), y = buffer.get(k + 4), z = buffer.get(k + 5);
            check(Math.abs(x * x + y * y + z * z - 1) < .001f);
            check(
                Math.abs(buffer.get(k)) < 8
                    && Math.abs(buffer.get(k + 1)) < 5
                    && Math.abs(buffer.get(k + 2)) < 3);
          }
        }
      }
    }
  }
}

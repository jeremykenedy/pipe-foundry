package com.jeremykenedy.pipefoundry;

import java.util.Random;

public final class FoundryOptions {
  public static final String[][] SCHEMA = {
    {"palette", "Finish", "workshop", "workshop", "chrome", "enamel"},
    {"pipes", "Pipe count", "4", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"},
    {"speed", "Motion", "gentle", "slow", "gentle", "flowing"},
    {"brightness", "Lighting", "balanced", "dim", "balanced", "bright"},
    {"thickness", "Pipe thickness", "standard", "slim", "standard", "heavy"},
    {"camera", "Camera", "drift", "drift", "fixed"},
    {"fittings", "Couplings", "on", "off", "on"}
  };
  public final int palette, pipes;
  public final boolean fittings, drift;
  public final float speed, brightness, radius;

  public FoundryOptions(String[] values, Random random, boolean randomize) {
    int[] choice = new int[SCHEMA.length];
    for (int i = 0; i < choice.length; i++)
      choice[i] = index(i, randomize ? "random" : values[i], random);
    palette = choice[0];
    fittings = choice[6] == 1;
    drift = choice[5] == 0;
    pipes = choice[1] + 1;
    radius = new float[] {.112f, .184f, .228f}[choice[4]];
    speed = new float[] {0.55f, 1f, 1.55f}[choice[2]];
    brightness = new float[] {.7f, 1f, 1.3f}[choice[3]];
  }

  private static int index(int row, String value, Random random) {
    String[] spec = SCHEMA[row];
    if ("random".equals(value)) return random.nextInt(spec.length - 3);
    for (int i = 3; i < spec.length; i++) if (spec[i].equals(value)) return i - 3;
    return java.util.Arrays.asList(spec).subList(3, spec.length).indexOf(spec[2]);
  }

  public static int row(String key) {
    for (int i = 0; i < SCHEMA.length; i++) if (SCHEMA[i][0].equals(key)) return i;
    return -1;
  }

  public static boolean supported(String key, String value) {
    if ("randomize_all".equals(key)) return "true".equals(value) || "false".equals(value);
    int row = row(key);
    if (row < 0 || value == null) return false;
    if ("random".equals(value)) return true;
    for (int i = 3; i < SCHEMA[row].length; i++) if (SCHEMA[row][i].equals(value)) return true;
    return false;
  }
}

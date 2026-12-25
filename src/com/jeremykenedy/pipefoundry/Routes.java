package com.jeremykenedy.pipefoundry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

/** Grow separate circuits from a layout that spans the display, even for one pipe. */
final class Routes {
  private Routes() {}

  private static final int[] DIRECTIONS = {1, -1, 32, -32, 1024, -1024};

  static int[][] create(int count, Random random) {
    boolean[] occupied = new boolean[7 * 1024];
    int[][] paths = new int[count][];
    ArrayList<ArrayList<Integer>> seeds = new ArrayList<>();
    int columns = count == 1 ? 1 : count <= 4 ? 2 : count <= 9 ? 3 : 4;
    int rows = (count + columns - 1) / columns;
    for (int i = 0; i < count; i++) {
      int row = i / columns, col = i % columns, span = Math.min(columns, count - row * columns);
      int x = 1 + 14 * col / span, y = 1 + 8 * row / rows, z = 1 + (col * 2 + row + 2) % 5;
      int w = 14 * (col + 1) / span + 1 - x, h = 8 * (row + 1) / rows + 1 - y;
      int start = x + 32 * y + 1024 * z;
      ArrayList<Integer> route = new ArrayList<>();
      for (int k = 0; k < w; k++) route.add(start + k);
      for (int k = 0; k < h; k++) route.add(start + w + 32 * k);
      for (int k = w; k > 0; k--) route.add(start + k + 32 * h);
      for (int k = h; k > 0; k--) route.add(start + 32 * k);
      for (int cell : route) occupied[cell] = true;
      seeds.add(route);
    }
    for (int i = 0; i < count; i++)
      paths[i] = grow(seeds.get(i), occupied, random, 22 + 60 / count);
    return paths;
  }

  // Replace a run by three sides of a rectangle. Check every new grid point before committing.
  private static int[] grow(ArrayList<Integer> route, boolean[] occupied, Random random, int goal) {
    for (int attempt = 0; attempt < goal * 6 && route.size() < goal; attempt++) {
      int k = random.nextInt(route.size() - 1), step = route.get(k + 1) - route.get(k);
      int delta = DIRECTIONS[random.nextInt(6)];
      if (Math.abs(delta) == Math.abs(step)) continue;
      int end = k + 1;
      while (end - k < 4 && end + 1 < route.size() && route.get(end + 1) - route.get(end) == step)
        end++;
      int height = 1 + random.nextInt(3);
      ArrayList<Integer> bend = new ArrayList<>();
      for (int h = 1; h < height; h++) bend.add(route.get(k) + h * delta);
      for (int j = k; j <= end; j++) bend.add(route.get(j) + height * delta);
      for (int h = height - 1; h > 0; h--) bend.add(route.get(end) + h * delta);
      boolean clear = true;
      for (int p : bend) {
        int x = p & 31, y = (p >> 5) & 31, z = p >> 10;
        if (x < 1 || x > 15 || y < 1 || y > 9 || z < 1 || z > 5 || occupied[p]) clear = false;
      }
      if (!clear) continue;
      for (int j = k + 1; j < end; j++) occupied[route.get(j)] = false;
      route.subList(k + 1, end).clear();
      route.addAll(k + 1, bend);
      for (int cell : bend) occupied[cell] = true;
    }
    Collections.rotate(route, random.nextInt(route.size()));
    int[] path = new int[route.size()];
    for (int j = 0; j < path.length; j++) path[j] = route.get(j);
    return path;
  }
}

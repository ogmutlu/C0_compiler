// expect: exit 27
int main() {
  int[][] a = alloc_array(int[], 3);
  for (int i = 0; i < 3; i += 1) {
    a[i] = alloc_array(int, i + 1);
    for (int j = 0; j <= i; j += 1) a[i][j] = i * 10 + j;
  }
  return a[2][2] + a[1][1] - a[0][0] - 6;
}

// expect: exit 0
// input: compiler
// output: ceilmopr
int sort(int[] a, int n) {
  for (int i = 0; i < n; i += 1) {
    for (int j = 0; j + 1 < n - i; j += 1) {
      if (a[j] > a[j + 1]) {
        int t = a[j];
        a[j] = a[j + 1];
        a[j + 1] = t;
      }
    }
  }
  return 0;
}
int main() {
  int[] a = alloc_array(int, 8);
  int n = 0;
  for (int c = read(); c != -1; c = read()) {
    a[n] = c;
    n += 1;
  }
  sort(a, n);
  for (int i = 0; i < n; i += 1) print(a[i]);
  return 0;
}

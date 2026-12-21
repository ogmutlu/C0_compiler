// expect: exit 1
int main() {
  int n = 1000000;
  int[] a = alloc_array(int, n);
  for (int i = 0; i < n; i += 1) a[i] = i;
  int errors = 0;
  for (int i = 0; i < n; i += 1) if (a[i] != i) errors += 1;
  return errors + 1;
}

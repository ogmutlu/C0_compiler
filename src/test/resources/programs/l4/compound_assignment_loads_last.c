// expect: exit 12
int change(int[] a) {
  a[0] = 10;
  return 2;
}
int main() {
  int[] a = alloc_array(int, 1);
  a[0] = 1;
  a[0] += change(a);
  return a[0];
}

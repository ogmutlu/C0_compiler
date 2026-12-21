// expect: SIGABRT
int main() {
  int[] a = alloc_array(int, 3);
  a[3] = 1;
  return 0;
}

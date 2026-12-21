// expect: SIGABRT
int main() {
  int n = -1;
  int[] a = alloc_array(int, n);
  return 0;
}

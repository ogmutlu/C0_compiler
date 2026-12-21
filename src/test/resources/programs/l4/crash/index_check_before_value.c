// expect: SIGABRT
int main() {
  int[] a = alloc_array(int, 1);
  a[-1] = 1 / 0;
  return 0;
}

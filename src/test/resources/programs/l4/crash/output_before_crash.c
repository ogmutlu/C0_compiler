// expect: SIGABRT
// output: 01
int main() {
  int[] a = alloc_array(int, 1);
  for (int i = 0; i < 2; i += 1) {
    print(48 + i);
    flush();
    a[i] = i;
  }
  return 0;
}

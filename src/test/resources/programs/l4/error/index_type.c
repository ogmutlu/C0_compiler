// expect: semantic error
int main() {
  int[] a = alloc_array(int, 1);
  return a[true];
}

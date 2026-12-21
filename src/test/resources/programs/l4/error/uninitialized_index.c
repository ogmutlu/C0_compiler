// expect: semantic error
int main() {
  int i;
  int[] a = alloc_array(int, 1);
  a[i] = 1;
  return 0;
}

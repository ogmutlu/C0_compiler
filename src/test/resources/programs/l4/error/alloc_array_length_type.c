// expect: semantic error
int main() {
  int[] a = alloc_array(int, true);
  return 0;
}

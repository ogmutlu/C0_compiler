// expect: exit 1
int main() {
  int[] a = alloc_array(int, 0);
  int[] b = alloc_array(int, 0);
  int[] c = a;
  return a == c && a != b ? 1 : 2;
}

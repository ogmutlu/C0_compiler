// expect: exit 45
int f(int a, int* b, int c, int[] d, int e, int* f, int g, int* h, int[] i) {
  return a + *b + c + d[0] + e + *f + g + *h + i[0];
}
int* p(int x) {
  int* p = alloc(int);
  *p = x;
  return p;
}
int[] a(int x) {
  int[] a = alloc_array(int, 1);
  a[0] = x;
  return a;
}
int main() {
  return f(1, p(2), 3, a(4), 5, p(6), 7, p(8), a(9));
}

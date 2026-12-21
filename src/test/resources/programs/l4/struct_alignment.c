// expect: exit 1
struct Mixed {
  bool a;
  int* b;
  int c;
  int[] d;
  bool e;
};
int main() {
  struct Mixed[] m = alloc_array(struct Mixed, 2);
  for (int i = 0; i < 2; i += 1) {
    m[i].a = true;
    m[i].b = alloc(int);
    m[i].c = -1;
    m[i].d = alloc_array(int, i + 1);
    m[i].e = true;
    *(m[i].b) = i;
    m[i].d[i] = i;
  }
  for (int i = 0; i < 2; i += 1) {
    if (!m[i].a || *(m[i].b) != i || m[i].c != -1 || m[i].d[i] != i || !m[i].e) return 2;
  }
  return 1;
}

// expect: exit 0
struct Inner {
  bool flag;
  int* pointer;
};
struct Outer {
  int number;
  struct Inner inner;
  int[] array;
};
int main() {
  struct Outer* o = alloc(struct Outer);
  if (o->inner.flag || o->inner.pointer != NULL) return 1;
  int** p = alloc(int*);
  if (*p != NULL) return 2;
  bool[] b = alloc_array(bool, 3);
  if (b[0] || b[1] || b[2]) return 3;
  return o->number;
}

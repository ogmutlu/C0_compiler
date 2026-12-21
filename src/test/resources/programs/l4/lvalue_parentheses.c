// expect: exit 6
struct Point {
  int x;
  int y;
};
int main() {
  struct Point* p = alloc(struct Point);
  (*p).x = 1;
  ((p)->y) = 2;
  int[] a = alloc_array(int, 1);
  (a)[0] = 3;
  return (p->x) + p->y + (a[0]);
}

// expect: exit 12
struct Point {
  int x;
  int y;
};
int main() {
  int[]* a = alloc(int[]);
  *a = alloc_array(int, 2);
  *a[1] = 5;
  struct Point* p = alloc(struct Point);
  *p.y = 7;
  return *a[1] + *p.y;
}

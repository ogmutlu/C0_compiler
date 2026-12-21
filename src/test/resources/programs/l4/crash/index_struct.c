// expect: SIGABRT
struct Point {
  int x;
  int y;
};
int main() {
  struct Point[] a = alloc_array(struct Point, 3);
  return a[4].x;
}

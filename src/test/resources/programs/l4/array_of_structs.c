// expect: exit 33
struct Point {
  int x;
  int y;
};
int main() {
  struct Point[] points = alloc_array(struct Point, 3);
  points[1].x = 11;
  points[2].y = 22;
  points[0] .x = points[1].x + points[2].y;
  return points[0].x + points[0].y + points[1].y;
}

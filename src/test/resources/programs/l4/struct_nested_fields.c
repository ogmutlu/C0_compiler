// expect: exit 6
struct Line {
  bool visible;
  struct Point from;
  struct Point to;
};
struct Point {
  int x;
  int y;
};
int main() {
  struct Line* line = alloc(struct Line);
  line->visible = true;
  line->from.x = 1;
  line->from.y = 2;
  line->to.y = 3;
  return line->from.x + line->from.y + (*line).to.y + line->to.x;
}

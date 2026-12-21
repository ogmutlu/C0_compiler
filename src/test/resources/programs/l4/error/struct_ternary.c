// expect: semantic error
struct Point {
  int x;
  int y;
};
int main() {
  struct Point* p = alloc(struct Point);
  return (true ? *p : *p).x;
}

// expect: semantic error
struct Point {
  int x;
  int y;
};
int main() {
  struct Point* p = alloc(struct Point);
  struct Point* q = alloc(struct Point);
  *p = *q;
  return 0;
}

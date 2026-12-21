// expect: semantic error
struct Point {
  int x;
  int y;
};
int f(struct Point p) {
  return 0;
}
int main() {
  return 0;
}

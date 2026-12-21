// expect: semantic error
struct Point {
  int x;
  int y;
};
struct Point f() {
  return *alloc(struct Point);
}
int main() {
  return 0;
}

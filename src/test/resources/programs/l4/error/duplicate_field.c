// expect: semantic error
struct A {
  int x;
  bool x;
};
int main() {
  return 0;
}

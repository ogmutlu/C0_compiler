// expect: semantic error
int foo(int x) {
  int x = 1;
  return x;
}
int main() {
  return 0;
}

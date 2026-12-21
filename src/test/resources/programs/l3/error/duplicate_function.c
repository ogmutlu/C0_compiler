// expect: semantic error
int foo() {
  return 0;
}
int foo(int x) {
  return x;
}
int main() {
  return 0;
}

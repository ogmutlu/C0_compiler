// expect: parse error
int foo(int x,) {
  return x;
}
int main() {
  return 0;
}

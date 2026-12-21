// expect: semantic error
int foo(int x) {
  return x;
}
int main() {
  return foo();
}

// expect: exit 21
int foo(int a) {
  a = 42;
  return 0;
}
int main() {
  int localVar = 21;
  foo(localVar);
  return localVar;
}

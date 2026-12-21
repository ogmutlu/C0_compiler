// expect: semantic error
struct A {
  int x;
  struct B b;
};
struct B {
  struct C c;
};
struct C {
  struct A a;
};
int main() {
  return 0;
}

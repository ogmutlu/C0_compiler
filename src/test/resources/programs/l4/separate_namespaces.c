// expect: exit 10
struct foo {
  int foo;
};
struct bar {
  int foo;
};
struct foo* foo(int bar) {
  struct foo*foo = alloc(struct foo);
  foo->foo = bar;
  return foo;
}
int main() {
  struct bar* bar = alloc(struct bar);
  bar->foo = 7;
  return foo(3)->foo + bar->foo;
}

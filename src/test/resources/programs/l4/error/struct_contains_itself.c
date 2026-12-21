// expect: semantic error
struct Foo {
  struct Foo field;
};
int main() {
  return 0;
}

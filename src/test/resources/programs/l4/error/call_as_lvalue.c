// expect: parse error
int* f() {
  return alloc(int);
}
int main() {
  *f() = 1;
  return 0;
}

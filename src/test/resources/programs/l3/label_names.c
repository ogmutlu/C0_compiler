// expect: exit 3
int f_block0(bool x) {
  if (x) return 1;
  return 2;
}
int f(bool x) {
  if (x) return 1;
  return 2;
}
int main() {
  return f(true) + f_block0(false);
}

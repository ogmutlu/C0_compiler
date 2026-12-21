// expect: exit 15
// output: A
int exit(int x) {
  return x + 1;
}
int abort() {
  return 2;
}
int putchar(int c) {
  return 3;
}
int malloc() {
  return 4;
}
int main() {
  print(65);
  return exit(5) + abort() + putchar(66) + malloc();
}

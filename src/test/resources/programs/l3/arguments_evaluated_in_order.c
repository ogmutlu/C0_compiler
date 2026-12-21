// expect: exit 0
// output: ABCF
int p(int c) {
  print(c);
  return c;
}
int f(int a, int b, int c) {
  return p(c + 3) - c - 3;
}
int main() {
  return f(p(65), p(66), p(67));
}

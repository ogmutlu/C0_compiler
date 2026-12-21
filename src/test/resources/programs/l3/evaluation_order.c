// expect: exit 3
// output: ABCD
int p(int c, int result) {
  print(c);
  return result;
}
int main() {
  int x = p(65, 1) + p(66, 2) * p(67, 1);
  return p(68, x);
}

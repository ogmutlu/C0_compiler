// expect: exit 3
// output: 0123
int next(int x) {
  print(48 + x);
  return x + 1;
}
int main() {
  int i = 0;
  while (next(i) < 4) i += 1;
  return i;
}

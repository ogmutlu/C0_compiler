// expect: exit 6
int x(int x) {
  return x + 1;
}
int main() {
  int main = 5;
  int y = x(main);
  return y;
}

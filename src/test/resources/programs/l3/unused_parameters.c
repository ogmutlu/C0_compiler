// expect: exit 3
int f(int a, int b, int c) {
  return b;
}
int main() {
  return f(1, 3, 2);
}

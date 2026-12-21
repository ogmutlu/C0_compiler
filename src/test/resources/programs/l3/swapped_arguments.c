// expect: exit 3
int f(int a, int b, int n) {
  if (n == 0) return a * 10 + b - 18;
  return f(b, a, n - 1);
}
int main() {
  return f(1, 2, 3);
}

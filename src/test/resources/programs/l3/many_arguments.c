// expect: exit 66
int f(int a, int b, int c, int d, int e, int f, int g, int h, int i) {
  return a * 1 + b * 2 + c * 3 + d * 4 + e * 5 + f * 6 + g * 7 + h * 8 + i * 9;
}
int main() {
  int x = f(9, 8, 7, 6, 5, 4, 3, 2, 1);
  if (x != 165) return 1;
  return x - 99;
}

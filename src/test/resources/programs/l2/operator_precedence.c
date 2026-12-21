// expect: exit 1
int main() {
  if ((1 | 2 ^ 3 & 2) != 1) return 2;
  if (1 + 1 << 2 != 8) return 3;
  if (!(1 < 2 == true)) return 4;
  if (!(true || false && false)) return 5;
  if (-1 * 2 != -2) return 6;
  return 1;
}

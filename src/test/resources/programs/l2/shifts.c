// expect: exit 1
int main() {
  if (-8 >> 1 != -4) return 2;
  if (1 << 33 != 2) return 3;
  if (1 << -1 != -2147483648) return 4;
  if (-1 >> 31 != -1) return 5;
  return 1;
}

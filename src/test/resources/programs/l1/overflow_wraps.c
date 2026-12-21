// expect: exit 1
int main() {
  int max = 2147483647;
  if (max + 1 != -2147483648) return 2;
  if (-2147483648 - 1 != max) return 3;
  if (65536 * 65536 != 0) return 4;
  if (-(-2147483648) != -2147483648) return 5;
  return 1;
}

// expect: exit 1
int main() {
  int a = -7;
  if (a / 2 != -3) return 2;
  if (a % 2 != -1) return 3;
  if (7 / -2 != -3) return 4;
  if (7 % -2 != 1) return 5;
  return 1;
}

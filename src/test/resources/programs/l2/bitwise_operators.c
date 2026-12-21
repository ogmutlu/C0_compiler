// expect: exit 1
int main() {
  if ((12 & 10) != 8) return 2;
  if ((12 | 10) != 14) return 3;
  if ((12 ^ 10) != 6) return 4;
  if (~0 != -1) return 5;
  return 1;
}

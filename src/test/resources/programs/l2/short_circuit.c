// expect: exit 3
int main() {
  int zero = 0;
  if (false && 1 / zero == 0) return 1;
  if (true || 1 / zero == 0) return 3;
  return 2;
}

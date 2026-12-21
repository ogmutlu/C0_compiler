// expect: exit 64
int depth(int n) {
  if (n == 0) return 0;
  return depth(n - 1) + 1;
}
int main() {
  return depth(100000) % 256 - 96;
}

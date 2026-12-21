// expect: exit 1
bool even(int n) {
  if (n == 0) return true;
  return odd(n - 1);
}
bool odd(int n) {
  if (n == 0) return false;
  return even(n - 1);
}
int main() {
  return even(100) && !odd(42) ? 1 : 0;
}

// expect: exit 52
int main() {
  int x = 6;
  x <<= 3;
  x |= 7;
  x ^= 3;
  x &= 60;
  x <<= 1;
  x >>= 1;
  return x;
}

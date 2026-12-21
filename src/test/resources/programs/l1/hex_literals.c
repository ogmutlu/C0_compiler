// expect: exit 255
int main() {
  int x = 0xFFFFFFFF;
  int y = 0Xff;
  if (x != -1) return 1;
  return y;
}

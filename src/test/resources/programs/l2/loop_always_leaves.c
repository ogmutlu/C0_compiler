// expect: exit 3
int main() {
  int x = 3;
  for (int i = 0; i < 5; i += 1) {
    if (x > 0) return x;
    else break;
  }
  return 4;
}

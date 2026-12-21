// expect: semantic error
int main() {
  int x;
  for (int i = 0; i < 2; i += x) {
    if (i == 1) continue;
    x = 1;
  }
  return 0;
}

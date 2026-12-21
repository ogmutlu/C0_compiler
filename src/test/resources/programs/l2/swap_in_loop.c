// expect: exit 12
int main() {
  int a = 1;
  int b = 2;
  for (int i = 0; i < 3; i += 1) {
    int t = a;
    a = b;
    b = t;
  }
  return b * 10 + a;
}

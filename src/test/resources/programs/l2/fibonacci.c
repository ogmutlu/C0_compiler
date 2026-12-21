// expect: exit 233
int main() {
  int a = 0;
  int b = 1;
  for (int i = 0; i < 13; i += 1) {
    int t = a + b;
    a = b;
    b = t;
  }
  return a;
}

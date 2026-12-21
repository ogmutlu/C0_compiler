// expect: exit 231
int main() {
  int a = 1;
  int b = 2;
  int c = 3;
  for (int i = 0; i < 4; i += 1) {
    int t = a;
    a = b;
    b = c;
    c = t;
  }
  return a * 100 + b * 10 + c;
}

// expect: exit 1
int sub(int a, int b) {
  return a - b;
}
int main() {
  int a = 1;
  int b = 2;
  return sub(b, a);
}

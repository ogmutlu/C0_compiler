// expect: exit 55
int id(int x) {
  int a = x + 1;
  int b = a + 1;
  int c = b + 1;
  return x + a + b + c - 3 * x - 6;
}
int main() {
  int v1 = id(1);
  int v2 = id(2);
  int v3 = id(3);
  int v4 = id(4);
  int v5 = id(5);
  int v6 = id(6);
  int v7 = id(7);
  int v8 = id(8);
  int v9 = id(9);
  int v10 = id(10);
  return v1 + v2 + v3 + v4 + v5 + v6 + v7 + v8 + v9 + v10;
}

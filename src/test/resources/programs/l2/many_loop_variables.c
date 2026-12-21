// expect: exit 78
int main() {
  int v1 = 1;
  int v2 = 2;
  int v3 = 3;
  int v4 = 4;
  int v5 = 5;
  int v6 = 6;
  int v7 = 7;
  int v8 = 8;
  int v9 = 9;
  int v10 = 10;
  int v11 = 11;
  int v12 = 12;
  for (int i = 0; i < 12; i += 1) {
    int t = v1;
    v1 = v2;
    v2 = v3;
    v3 = v4;
    v4 = v5;
    v5 = v6;
    v6 = v7;
    v7 = v8;
    v8 = v9;
    v9 = v10;
    v10 = v11;
    v11 = v12;
    v12 = t;
  }
  if (v1 != 1 || v12 != 12) return 1;
  return v1 + v2 + v3 + v4 + v5 + v6 + v7 + v8 + v9 + v10 + v11 + v12;
}

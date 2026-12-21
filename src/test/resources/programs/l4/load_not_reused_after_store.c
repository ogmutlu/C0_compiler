// expect: exit 3
int main() {
  int* p = alloc(int);
  int* q = p;
  int a = *p + 1;
  *q = 2;
  int b = *p;
  return a + b;
}

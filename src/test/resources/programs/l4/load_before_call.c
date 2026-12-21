// expect: exit 3
int change(int* p) {
  *p = 10;
  return 2;
}
int main() {
  int* p = alloc(int);
  *p = 1;
  return *p + change(p);
}

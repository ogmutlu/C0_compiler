// expect: exit 9
int set(int* p, int value) {
  *p = value;
  return 0;
}
int main() {
  int* p = alloc(int);
  int* q = p;
  set(q, 9);
  return *p;
}

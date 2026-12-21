// expect: exit 28
int id(int x) {
  return x;
}
int main() {
  int* p1 = alloc(int);
  int* p2 = alloc(int);
  int* p3 = alloc(int);
  int* p4 = alloc(int);
  int* p5 = alloc(int);
  int* p6 = alloc(int);
  int* p7 = alloc(int);
  *p1 = id(1);
  *p2 = id(2);
  *p3 = id(3);
  *p4 = id(4);
  *p5 = id(5);
  *p6 = id(6);
  *p7 = id(7);
  return *p1 + *p2 + *p3 + *p4 + *p5 + *p6 + *p7;
}

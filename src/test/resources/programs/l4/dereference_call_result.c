// expect: exit 8
int* make(int value) {
  int* p = alloc(int);
  *p = value;
  return p;
}
int main() {
  return *make(4) * *make(2);
}

// expect: exit 42
int main() {
  int* p = alloc(int);
  *p = 41;
  *p += 1;
  return *p;
}

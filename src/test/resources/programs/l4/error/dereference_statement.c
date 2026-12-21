// expect: parse error
int main() {
  int* p = alloc(int);
  *p;
  return 0;
}

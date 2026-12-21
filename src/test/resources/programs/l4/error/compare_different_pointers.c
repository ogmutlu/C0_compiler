// expect: semantic error
int main() {
  int* p = alloc(int);
  bool* q = alloc(bool);
  return p == q ? 1 : 0;
}

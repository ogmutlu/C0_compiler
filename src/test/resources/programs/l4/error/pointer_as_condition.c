// expect: semantic error
int main() {
  int* p = alloc(int);
  if (p) return 1;
  return 0;
}

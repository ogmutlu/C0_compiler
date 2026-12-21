// expect: semantic error
int main() {
  int* p = alloc(int);
  p += 1;
  return 0;
}

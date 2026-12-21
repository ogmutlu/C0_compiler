// expect: semantic error
int main() {
  int* p = alloc(int);
  return p[0];
}

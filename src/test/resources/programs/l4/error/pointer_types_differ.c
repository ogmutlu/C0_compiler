// expect: semantic error
int main() {
  int* p = alloc(bool);
  return 0;
}

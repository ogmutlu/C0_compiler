// expect: SIGSEGV
int main() {
  int* p = NULL;
  int x = *p;
  return 0;
}

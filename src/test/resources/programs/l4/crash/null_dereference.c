// expect: SIGSEGV
int main() {
  int* p = NULL;
  return *p;
}

// expect: SIGSEGV
int main() {
  int[]* a = alloc(int[]);
  return (*a)[100000];
}

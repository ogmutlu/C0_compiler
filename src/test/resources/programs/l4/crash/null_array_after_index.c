// expect: SIGFPE
int main() {
  int[]* a = alloc(int[]);
  return (*a)[1 / 0];
}

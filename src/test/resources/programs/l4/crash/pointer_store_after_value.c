// expect: SIGFPE
int main() {
  int* p = NULL;
  *p = 1 / 0;
  return 0;
}

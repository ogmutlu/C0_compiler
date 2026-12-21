// expect: SIGFPE
int main() {
  int x = 0;
  return 5 % x;
}

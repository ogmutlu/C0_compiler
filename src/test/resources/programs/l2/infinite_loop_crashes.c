// expect: SIGFPE
int main() {
  int x = 10;
  while (true) {
    int y = 1 / x;
    x -= 1;
  }
  return 0;
}

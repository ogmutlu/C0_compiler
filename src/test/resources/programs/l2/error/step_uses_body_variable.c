// expect: semantic error
int main() {
  for (int i = 0; i < 2; i += x) {
    int x = 1;
  }
  return 0;
}

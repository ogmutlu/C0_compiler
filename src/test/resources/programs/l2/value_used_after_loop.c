// expect: exit 17
int main() {
  int last = 0;
  int i = 0;
  while (i < 10) {
    last = i;
    i += 3;
  }
  return last + i - 4;
}

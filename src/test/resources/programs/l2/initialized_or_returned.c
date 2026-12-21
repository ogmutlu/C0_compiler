// expect: exit 4
int main() {
  int x;
  if (2 < 1) {
    return 1;
  } else {
    x = 4;
  }
  return x;
}

// expect: exit 5
int main() {
  int x = 5;
  while (true) {
    { break; }
    x = 6;
  }
  return x;
}

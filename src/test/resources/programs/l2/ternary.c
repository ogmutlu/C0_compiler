// expect: exit 12
int main() {
  int x = 5;
  int y = x > 3 ? 10 : 20;
  int z = x > 8 ? 1 : x > 4 ? 2 : 3;
  return y + z;
}

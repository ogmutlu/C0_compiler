// expect: exit 2
int main() {
  int x = 5;
  if (x < 3) return 1;
  else if (x < 10) return 2;
  else return 3;
}

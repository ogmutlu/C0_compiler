// expect: exit 6
int main() {
  int sum = 0;
  {
    int x = 1;
    sum += x;
  }
  {
    int x = 2;
    sum += x;
  }
  for (int x = 3; x < 4; x += 1) sum += x;
  return sum;
}

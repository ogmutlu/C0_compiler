// expect: exit 25
int main() {
  int sum = 0;
  int i = 0;
  while (i < 10) {
    i += 1;
    if (i % 2 == 0) continue;
    sum += i;
  }
  return sum;
}

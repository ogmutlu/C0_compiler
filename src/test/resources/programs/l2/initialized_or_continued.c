// expect: exit 20
int main() {
  int sum = 0;
  for (int i = 0; i < 10; i += 1) {
    int x;
    if (i % 2 == 1) continue;
    else x = i;
    sum += x;
  }
  return sum;
}

// expect: exit 120
int main() {
  int product = 1;
  for (int i = 1; i <= 5; i += 1) product *= i;
  return product;
}

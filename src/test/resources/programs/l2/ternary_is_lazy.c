// expect: exit 4
int main() {
  int zero = 0;
  return zero == 0 ? 4 : 1 / zero;
}

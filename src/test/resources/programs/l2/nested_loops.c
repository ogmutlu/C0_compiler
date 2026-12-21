// expect: exit 100
int main() {
  int c = 0;
  for (int i = 0; i < 10; i += 1)
    for (int j = 0; j < 10; j += 1)
      c += 1;
  return c;
}

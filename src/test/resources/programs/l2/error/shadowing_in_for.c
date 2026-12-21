// expect: semantic error
int main() {
  int i = 1;
  for (int i = 0; i < 1; i += 1) { }
  return i;
}

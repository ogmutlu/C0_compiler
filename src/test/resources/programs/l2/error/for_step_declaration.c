// expect: semantic error
int main() {
  for (int i = 0; i < 1; int j = 1) { }
  return 0;
}

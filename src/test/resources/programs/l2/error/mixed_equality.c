// expect: semantic error
int main() {
  if (1 == true) return 1;
  return 0;
}

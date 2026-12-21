// expect: semantic error
int main() {
  int x;
  if (true) x = 1;
  return x;
}

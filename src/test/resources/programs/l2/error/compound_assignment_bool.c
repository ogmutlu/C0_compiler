// expect: semantic error
int main() {
  bool x = true;
  x &= false;
  return 0;
}

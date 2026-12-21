// expect: semantic error
int main() {
  int x = true ? 1 : false;
  return x;
}

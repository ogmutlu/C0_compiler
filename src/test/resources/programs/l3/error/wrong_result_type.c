// expect: semantic error
bool foo() {
  return true;
}
int main() {
  int x = foo();
  return x;
}

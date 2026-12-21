// expect: exit 2
int f(bool a, bool b) {
  return a ? b ? 1 : 2 : 3;
}
int main() {
  return f(true, 1 > 2);
}

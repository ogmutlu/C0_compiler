// expect: exit 1
int main() {
  if (true) return 1;
  else return 2;
  while (true) { }
  return 3;
}

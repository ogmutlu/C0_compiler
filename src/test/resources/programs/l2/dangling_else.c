// expect: exit 1
int main() {
  int x = 1;
  if (true) if (false) x = 2; else x = 1;
  if (false) if (true) x = 3; else x = 4;
  return x;
}

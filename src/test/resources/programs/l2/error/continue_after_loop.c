// expect: semantic error
int main() {
  while (false) { }
  continue;
  return 0;
}

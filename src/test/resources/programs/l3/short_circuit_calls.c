// expect: exit 0
// output: ACE
bool p(int c, bool result) {
  print(c);
  return result;
}
int main() {
  if (p(65, false) && p(66, true)) print(33);
  if (p(67, true) || p(68, true)) print(69);
  return 0;
}

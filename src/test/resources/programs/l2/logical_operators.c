// expect: exit 1
int main() {
  bool t = true;
  bool f = false;
  if (!(t && !f)) return 2;
  if (f || f) return 3;
  if (t == f) return 4;
  if ((t || f) != true) return 5;
  return 1;
}

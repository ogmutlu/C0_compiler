// expect: exit 4
int main() {
  struct Late* late = alloc(struct Late);
  late->x = 4;
  return late->x;
}
struct Late {
  int x;
};

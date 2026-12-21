// expect: exit 1
struct Empty {
};
int main() {
  struct Empty* a = alloc(struct Empty);
  struct Empty* b = alloc(struct Empty);
  struct Empty[] c = alloc_array(struct Empty, 3);
  return a != b && a != NULL ? 1 : 2;
}

// expect: exit 1
int main() {
  alloc(int);
  alloc_array(int, 3);
  return 1;
}

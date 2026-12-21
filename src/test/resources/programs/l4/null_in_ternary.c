// expect: exit 3
int main() {
  int* p = true ? NULL : alloc(int);
  int* q = p == NULL ? alloc(int) : NULL;
  *q = 3;
  return *q;
}

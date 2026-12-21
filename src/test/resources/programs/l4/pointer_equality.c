// expect: exit 1
int main() {
  int* p = alloc(int);
  int* q = alloc(int);
  int* r = p;
  if (p == q) return 2;
  if (p != r) return 3;
  if (p == NULL) return 4;
  if (NULL != NULL) return 5;
  if (*p != *q) return 6;
  return 1;
}

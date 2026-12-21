// expect: exit 5
int main() {
  int** p = alloc(int*);
  *p = alloc(int);
  **p = 5;
  int* q = *p;
  return *q;
}

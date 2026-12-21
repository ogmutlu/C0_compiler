// expect: exit 1
int* id(int* p) {
  if (p == NULL) return NULL;
  return p;
}
int main() {
  return id(NULL) == NULL ? 1 : 0;
}

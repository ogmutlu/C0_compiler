// expect: semantic error
int main() {
  return *(true ? NULL : NULL);
}

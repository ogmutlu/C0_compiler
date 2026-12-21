// expect: SIGSEGV
struct List {
  int value;
  struct List* next;
};
int main() {
  struct List* list = NULL;
  list->value = 1 / 0;
  return 0;
}

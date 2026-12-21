// expect: semantic error
struct List {
  int value;
  struct List* next;
};
int main() {
  struct List* list = alloc(struct List);
  return *list->next.value;
}

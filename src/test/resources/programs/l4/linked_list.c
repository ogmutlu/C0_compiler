// expect: exit 55
struct List {
  int value;
  struct List* next;
};
struct List* push(struct List* list, int value) {
  struct List* result = alloc(struct List);
  result->value = value;
  result->next = list;
  return result;
}
int main() {
  struct List* list = NULL;
  for (int i = 1; i <= 10; i += 1) list = push(list, i);
  int sum = 0;
  while (list != NULL) {
    sum += list->value;
    list = list->next;
  }
  return sum;
}

// expect: semantic error
struct List {
  int value;
  struct List* next;
};
int main() {
  return NULL->value;
}

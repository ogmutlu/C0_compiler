// expect: exit 5
// output: 01234
struct Tree {
  struct Tree* left;
  int key;
  struct Tree* right;
};
struct Tree* insert(struct Tree* tree, int key) {
  if (tree == NULL) {
    tree = alloc(struct Tree);
    tree->key = key;
  } else if (key < tree->key) {
    tree->left = insert(tree->left, key);
  } else if (key > tree->key) {
    tree->right = insert(tree->right, key);
  }
  return tree;
}
int show(struct Tree* tree) {
  if (tree == NULL) return 0;
  int left = show(tree->left);
  print(48 + tree->key);
  return left + 1 + show(tree->right);
}
int main() {
  struct Tree* tree = NULL;
  for (int i = 0; i < 10; i += 1) tree = insert(tree, i * 7 % 5);
  return show(tree);
}

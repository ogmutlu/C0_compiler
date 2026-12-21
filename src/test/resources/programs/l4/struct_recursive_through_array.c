// expect: exit 2
struct Node {
  struct Node[] children;
  int value;
};
int main() {
  struct Node* root = alloc(struct Node);
  root->children = alloc_array(struct Node, 3);
  root->children[1].children = alloc_array(struct Node, 1);
  root->children[1].children[0].value = 2;
  return root->children[1].children[0].value;
}

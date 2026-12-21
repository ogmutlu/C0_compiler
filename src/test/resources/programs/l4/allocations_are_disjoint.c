// expect: exit 45
int main() {
  int[] first = alloc_array(int, 10);
  int[] second = alloc_array(int, 10);
  for (int i = 0; i < 10; i += 1) {
    first[i] = i;
    second[i] = 100;
  }
  int sum = 0;
  for (int i = 0; i < 10; i += 1) sum += first[i];
  return sum;
}

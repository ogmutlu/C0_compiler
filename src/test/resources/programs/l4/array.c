// expect: exit 30
int main() {
  int[] a = alloc_array(int, 5);
  for (int i = 0; i < 5; i += 1) a[i] = i * i;
  int sum = 0;
  for (int i = 0; i < 5; i += 1) sum += a[i];
  return sum;
}

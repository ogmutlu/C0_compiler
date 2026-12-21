// expect: exit 15
int next(int* counter) {
  *counter += 1;
  return *counter;
}
int main() {
  int* counter = alloc(int);
  int[] a = alloc_array(int, 5);
  a[1] = 7;
  a[next(counter)] *= 2;
  return a[1] + *counter;
}

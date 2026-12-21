// expect: exit 30
int main() {
  int count = 0;
  for (int i = 0; i < 10; i += 1) {
    while (true) {
      count += 1;
      if (count % 3 == 0) break;
    }
  }
  return count;
}

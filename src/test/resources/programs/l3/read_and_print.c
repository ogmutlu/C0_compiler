// expect: exit 5
// input: hello
// output: hello
int main() {
  int count = 0;
  int c = read();
  while (c != -1) {
    print(c);
    c = read();
    count += 1;
  }
  return count;
}

// expect: SIGFPE
// output: A
int main() {
  print(65);
  flush();
  return 1 / 0;
}

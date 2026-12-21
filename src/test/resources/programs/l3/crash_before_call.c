// expect: SIGFPE
// output: 
int main() {
  int x = 0;
  print(1 / x);
  flush();
  return 0;
}

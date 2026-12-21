// expect: exit 2
int main() {
  int x = 5;
  x += 7;
  x -= 2;
  x *= 6;
  x /= 4;
  x %= 13;
  return x;
}

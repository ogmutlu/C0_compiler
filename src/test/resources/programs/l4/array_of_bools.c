// expect: exit 10
int main() {
  bool[] composite = alloc_array(bool, 30);
  int primes = 0;
  for (int i = 2; i < 30; i += 1) {
    if (composite[i]) continue;
    primes += 1;
    for (int j = i * i; j < 30; j += i) composite[j] = true;
  }
  return primes;
}

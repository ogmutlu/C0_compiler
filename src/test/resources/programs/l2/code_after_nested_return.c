// expect: exit 1
int main() {
  {
    {
      return 1;
    }
  }
  return 2;
}

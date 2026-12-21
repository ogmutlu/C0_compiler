// expect: exit 9
struct A {
  int a; int b; int c; int d; int e; int f; int g; int h;
};
struct B {
  struct A a; struct A b; struct A c; struct A d; struct A e; struct A f; struct A g; struct A h;
};
struct C {
  struct B a; struct B b; struct B c; struct B d; struct B e; struct B f; struct B g; struct B h;
};
struct D {
  struct C a; struct C b; struct C c; struct C d; struct C e; struct C f; struct C g; struct C h;
};
struct E {
  struct D a; struct D b; struct D c; struct D d; struct D e; struct D f; struct D g; struct D h;
};
struct F {
  struct E a; struct E b; struct E c; struct E d; struct E e; struct E f; struct E g; struct E h;
};
int main() {
  struct F* f = alloc(struct F);
  f->h.h.h.h.h.h = 9;
  return f->h.h.h.h.h.h + f->a.a.a.a.a.a;
}

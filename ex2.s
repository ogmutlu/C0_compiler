.global main
.global _main
.text
main:
call _main
movq %rax, %rdi
movq $0x3C, %rax
syscall
_main:
  pushq %rbp
  movq %rsp, %rbp
  subq $32, %rsp

.Lstart:
  movl $2147483646, %r10d
  movl $2, %r11d
  movl $3, %r12d

  movl %r11d, %r13d
  imull %r12d, %r13d

  movl %r13d, %r14d
  imull %r12d, %r14d
  movl $11, %r15d

  movl %r14d, %r9d
  imull %r15d, %r9d
  movl %r9d, -4(%rbp)
  movl $31, -8(%rbp)

  movl -4(%rbp), %r9d
  movl -8(%rbp), %r8d
  movl %r9d, %r9d
  imull %r8d, %r9d
  movl %r9d, -12(%rbp)
  movl $151, -16(%rbp)

  movl -12(%rbp), %r9d
  movl -16(%rbp), %r8d
  movl %r9d, %r9d
  imull %r8d, %r9d
  movl %r9d, -20(%rbp)
  movl $331, -24(%rbp)

  movl -20(%rbp), %r9d
  movl -24(%rbp), %r8d
  movl %r9d, %r9d
  imull %r8d, %r9d
  movl %r9d, -28(%rbp)

  movl -28(%rbp), %r8d
  movl %r10d, %eax
  cltd
  idivl %r8d
  movl %eax, -32(%rbp)
  movl -32(%rbp), %eax
  leave
  ret


.Lend:


.section .note.GNU-stack,"",@progbits

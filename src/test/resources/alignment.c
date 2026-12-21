#include <stdint.h>
#include <unistd.h>

// replaces the function from libc, the frame address is a multiple of 16 iff the stack was aligned at the call
int putchar(int c) {
    if ((uintptr_t) __builtin_frame_address(0) % 16 != 0) {
        _exit(1);
    }
    return c;
}

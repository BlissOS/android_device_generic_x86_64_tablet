/*
 * Sends kernel messages to VT 1 only.
 *
 * Without a console= argument (a fresh install's stock GRUB entry) the kernel prints to whichever
 * VT is in front, so every console, F2-F6 included, fills with log lines. TIOCL_SETKMSGREDIRECT
 * pins them to one VT; it needs CAP_SYS_ADMIN, which is why this is its own oneshot rather than
 * part of SurfaceFlinger's console setup.
 */
#include <errno.h>
#include <fcntl.h>
#include <stdio.h>
#include <string.h>
#include <sys/ioctl.h>
#include <unistd.h>

#define TIOCL_SETKMSGREDIRECT 11
#define KMSG_VT 1

int main(void) {
    int fd = open("/dev/tty0", O_RDWR | O_NOCTTY | O_CLOEXEC);
    if (fd < 0) {
        fprintf(stderr, "kmsg_to_tty1: open /dev/tty0: %s\n", strerror(errno));
        return 1;
    }
    char arg[2] = {TIOCL_SETKMSGREDIRECT, KMSG_VT};
    int ret = ioctl(fd, TIOCLINUX, arg);
    if (ret < 0) {
        fprintf(stderr, "kmsg_to_tty1: TIOCLINUX: %s\n", strerror(errno));
    }
    close(fd);
    return ret < 0 ? 1 : 0;
}

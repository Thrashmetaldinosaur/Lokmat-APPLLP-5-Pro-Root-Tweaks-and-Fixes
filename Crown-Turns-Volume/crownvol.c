/*
 * crownvol: APPLLP 5 Pro crown -> volume.
 * Grabs the rotary encoder exclusively (so apps no longer get crown scrolls)
 * and turns each detent into a VOLUME_UP / VOLUME_DOWN key press on a small
 * virtual uinput keyboard, so Android shows its normal volume UI.
 * Usage: crownvol [-d /dev/input/eventN] [-i]   (-i swaps direction)
 * Stop it (kill) and the crown scrolls again immediately.
 */
#include <errno.h>
#include <fcntl.h>
#include <linux/input.h>
#include <linux/uinput.h>
#include <stdio.h>
#include <string.h>
#include <sys/ioctl.h>
#include <unistd.h>

static void emit(int fd, int type, int code, int value) {
    struct input_event ev;
    memset(&ev, 0, sizeof(ev));
    ev.type = type; ev.code = code; ev.value = value;
    if (write(fd, &ev, sizeof(ev)) < 0) perror("uinput write");
}

static void tap(int ufd, int key) {
    emit(ufd, EV_KEY, key, 1); emit(ufd, EV_SYN, SYN_REPORT, 0);
    emit(ufd, EV_KEY, key, 0); emit(ufd, EV_SYN, SYN_REPORT, 0);
}

static int find_encoder(char *out, size_t n) {
    for (int i = 0; i < 32; i++) {
        char path[64], name[128] = {0};
        snprintf(path, sizeof(path), "/dev/input/event%d", i);
        int fd = open(path, O_RDONLY);
        if (fd < 0) continue;
        ioctl(fd, EVIOCGNAME(sizeof(name) - 1), name);
        close(fd);
        if (strcmp(name, "rotary-encoder") == 0) { snprintf(out, n, "%s", path); return 0; }
    }
    return -1;
}

int main(int argc, char **argv) {
    char dev[64] = {0};
    int invert = 0;
    for (int i = 1; i < argc; i++) {
        if (!strcmp(argv[i], "-i")) invert = 1;
        else if (!strcmp(argv[i], "-d") && i + 1 < argc) snprintf(dev, sizeof(dev), "%s", argv[++i]);
    }
    if (!dev[0] && find_encoder(dev, sizeof(dev))) { fprintf(stderr, "rotary-encoder not found\n"); return 1; }

    int ufd = open("/dev/uinput", O_WRONLY | O_NONBLOCK);
    if (ufd < 0) { perror("open /dev/uinput"); return 1; }
    ioctl(ufd, UI_SET_EVBIT, EV_KEY);
    ioctl(ufd, UI_SET_KEYBIT, KEY_VOLUMEUP);
    ioctl(ufd, UI_SET_KEYBIT, KEY_VOLUMEDOWN);
    struct uinput_setup us;
    memset(&us, 0, sizeof(us));
    us.id.bustype = BUS_VIRTUAL; us.id.vendor = 0x5a5a; us.id.product = 0x0005;
    snprintf(us.name, UINPUT_MAX_NAME_SIZE, "appllp5-crown-volume");
    if (ioctl(ufd, UI_DEV_SETUP, &us) < 0 || ioctl(ufd, UI_DEV_CREATE) < 0) { perror("uinput create"); return 1; }

    int efd = open(dev, O_RDONLY);
    if (efd < 0) { perror(dev); return 1; }
    if (ioctl(efd, EVIOCGRAB, 1) < 0) { perror("EVIOCGRAB"); return 1; }
    fprintf(stderr, "crownvol: grabbed %s, invert=%d\n", dev, invert);

    struct input_event ev;
    for (;;) {
        ssize_t r = read(efd, &ev, sizeof(ev));
        if (r < 0 && errno == EINTR) continue;
        if (r != (ssize_t) sizeof(ev)) { perror("read"); break; }
        if (ev.type != EV_REL || ev.code != REL_WHEEL || ev.value == 0) continue;
        int up = (ev.value > 0) != invert;
        int n = ev.value > 0 ? ev.value : -ev.value;
        while (n-- > 0) tap(ufd, up ? KEY_VOLUMEUP : KEY_VOLUMEDOWN);
    }
    ioctl(efd, EVIOCGRAB, 0);
    ioctl(ufd, UI_DEV_DESTROY);
    return 1;
}

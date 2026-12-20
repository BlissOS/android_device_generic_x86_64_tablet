#
# Ax86 Logger — rolling logcat capture under /data/misc/logs
#

AX86_LOGGER_DIR := device/generic/x86_64_tablet/Ax86Logger

PRODUCT_PACKAGES += \
    Ax86Logger

PRODUCT_COPY_FILES += \
    $(AX86_LOGGER_DIR)/Ax86Logger.rc:$(TARGET_COPY_OUT_VENDOR)/etc/init/Ax86Logger.rc \
    $(AX86_LOGGER_DIR)/ax86_logger_dump.sh:$(TARGET_COPY_OUT_VENDOR)/bin/ax86_logger_dump.sh \
    $(AX86_LOGGER_DIR)/configs/priv-app-permissions-ax86logger.xml:$(TARGET_COPY_OUT_SYSTEM)/etc/permissions/priv-app-permissions-ax86logger.xml

PRODUCT_PROPERTY_OVERRIDES += \
    persist.ax86.logging.level=E \
    persist.ax86.logging.max_bytes=10485760 \
    persist.ax86.logging.max_files=10 \
    persist.ax86.logging.dir=/data/misc/logs \
    persist.ax86.logging.enabled=true

# Ax86 Logger needs system_server, so it misses boots that never complete. On
# non-user builds also run AOSP logpersist (logcatd) from post-fs-data, writing
# /data/misc/logd/logcat* (16 x 4 MiB) that recovery can pull.
ifneq ($(TARGET_BUILD_VARIANT),user)
PRODUCT_SYSTEM_PROPERTIES += \
    persist.logd.logpersistd=logcatd \
    persist.logd.logpersistd.buffer=all \
    persist.logd.logpersistd.size=16 \
    persist.logd.logpersistd.rotate_kbytes=4096
endif

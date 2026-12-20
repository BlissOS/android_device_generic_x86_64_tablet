# Celadon Intel Codec2 (MediaSDK_C2 + oneVPL), built beside ffmpeg-codec2.
# Runtime: only start the Intel C2 service on supported i915/xe (see init_hal_media).

INTEL_C2_DIR := device/generic/x86_64_tablet/media/intel-c2

BOARD_HAVE_MEDIASDK_CODEC2 := true
USE_ONEVPL := true

PRODUCT_PACKAGES += \
    libvpl \
    libmfx-gen \
    libmfx_c2_components_hw \
    android.hardware.media.c2-service.intel

PRODUCT_COPY_FILES += \
    $(INTEL_C2_DIR)/media_codecs_intel_c2_video.xml:$(TARGET_COPY_OUT_VENDOR)/etc/media_codecs_intel_c2_video.xml \
    $(INTEL_C2_DIR)/mfx_c2_store.conf:$(TARGET_COPY_OUT_VENDOR)/etc/mfx_c2_store.conf \
    $(INTEL_C2_DIR)/media_codecs_performance_c2_adl.xml:$(TARGET_COPY_OUT_VENDOR)/etc/media_codecs_performance_c2_adl.xml \
    $(INTEL_C2_DIR)/media_codecs_performance_c2_tgl.xml:$(TARGET_COPY_OUT_VENDOR)/etc/media_codecs_performance_c2_tgl.xml

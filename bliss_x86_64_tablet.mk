#
# Copyright (C) 2014 The Android-x86 Open Source Project
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#
# Inherit from those products. Most specific first.
$(call inherit-product,$(SRC_TARGET_DIR)/product/core_64_bit.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/full_base_telephony.mk)

# TV config
ifeq ($(USE_TV_BUILD), true)
$(call inherit-product, device/google/atv/products/atv_base.mk)

TARGET_ATV_FORCE_1080_SCALING := false
$(call inherit-product, vendor/bliss/config/common_tv.mk)
$(call inherit-product,$(LOCAL_PATH)/../device.mk)


endif

# Inherit lowram TV config for Go build
ifeq ($(USE_TV_LOWRAM), true)

BOARD_IS_GO_BUILD := true
$(call inherit-product, device/google/atv/products/atv_lowram_defaults.mk)
PRODUCT_PACKAGES += \
    TvLowRamOverlay

endif

# Inherit some common Lineage stuff.
$(call inherit-product, vendor/bliss/config/common_full_tablet.mk)

# Include from Android-x86 device
BOARD_IS_ZENITH_BUILD :=true
$(call inherit-product,$(LOCAL_PATH)/device.mk)

# Dual Shade (flags + overlay) and retro-style (theme packs, tablet system bar, Glass).
$(call inherit-product-if-exists, vendor/dual-shade/dual_shade.mk)
RETRO_STYLE_TYPE := material
RETRO_STYLE_LAYOUT := system_bar
$(call inherit-product-if-exists, vendor/retro-style/retro_style.mk)

# EthernetConfig (wired NIC settings UI + boot helper).
$(call inherit-product-if-exists, packages/apps/EthernetConfig/ethernet_config.mk)

# Cross-window / freeform Glass needs SurfaceFlinger background blur.
PRODUCT_PROPERTY_OVERRIDES += \
    ro.surface_flinger.supports_background_blur=1
PRODUCT_DEFAULT_PROPERTY_OVERRIDES += \
    ro.surface_flinger.supports_background_blur=1

# Display hub / desktop topology. persist.bass.desktopui is the runtime gate;
# androidboot.bass.desktopui is also on BOARD_KERNEL_CMDLINE for first boot.
PRODUCT_PROPERTY_OVERRIDES += \
    persist.bass.desktopui=1 \
    persist.wm.debug.force_desktop_first_on_default_display_for_testing=true \
    persist.wm.debug.desktop_mode_enforce_device_restrictions=false \
    persist.wm.debug.desktop_experience_devopts=1 \
    persist.wm.debug.show_home_behind_desktop=true \
    persist.sys.display.enable_on_connect.external=true \
    persist.sys.display.topology.second_position=right

# Overrides
PRODUCT_NAME := bliss_x86_64_tablet
PRODUCT_BRAND := Android-x86
PRODUCT_DEVICE := x86_64_tablet
PRODUCT_MODEL := Generic Android-x86_64

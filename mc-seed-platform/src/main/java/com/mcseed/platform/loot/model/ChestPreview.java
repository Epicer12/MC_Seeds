package com.mcseed.platform.loot.model;

import java.util.List;

/**
 * One valid visualization of requested loot in a 27-slot chest.
 * {@code slots[i]} is null for empty slots.
 */
public record ChestPreview(
        List<PreviewStack> slots,
        String disclaimer
) {
    public static final int CHEST_SIZE = 27;
    public static final String DEFAULT_DISCLAIMER =
            "This is one valid visualization of the requested loot. "
                    + "Actual slot positions may differ because Minecraft shuffles generated loot into chest slots.";
}

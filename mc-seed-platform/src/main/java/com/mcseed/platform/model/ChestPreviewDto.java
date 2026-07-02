package com.mcseed.platform.model;

import java.util.List;

public record ChestPreviewDto(
        List<ChestPreviewSlotDto> slots,
        String disclaimer
) {}

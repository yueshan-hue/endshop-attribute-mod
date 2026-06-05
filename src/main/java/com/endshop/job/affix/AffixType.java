package com.endshop.job.affix;

import net.minecraft.network.chat.Component;

public interface AffixType {
    String getName();
    Component getDisplayName(double value);
    Component getLoreText(double value);
    boolean isPositive();
}

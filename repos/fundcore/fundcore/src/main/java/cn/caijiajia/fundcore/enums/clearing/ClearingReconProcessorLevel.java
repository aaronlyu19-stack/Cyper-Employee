package cn.caijiajia.fundcore.enums.clearing;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum ClearingReconProcessorLevel {

    HIGH_LEVEL(1),
    MIDDLE_LEVEL(2),
    LOW_LEVEL (3),
    BASIC_LEVEL (99);

    private int level;
}

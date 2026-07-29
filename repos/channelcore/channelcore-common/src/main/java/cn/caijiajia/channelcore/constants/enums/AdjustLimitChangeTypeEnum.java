package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 调额调价类型枚举
 */
@Getter
@AllArgsConstructor
public enum AdjustLimitChangeTypeEnum {
    CHANGE_LIMIT_UP("提额/延长额度有效期");

    private String describe;
}
package cn.caijiajia.channelcore.openapi.constant.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 你我贷额度状态
 */
@Getter
@AllArgsConstructor
public enum NwdQuotaStatus {
    /**
     * 额度正常
     */
    NORMAL("0", "额度正常"),
    /**
     * 额度冻结
     */
    FROZEN("1", "额度冻结"),
    /**
     * 额度提升
     */
    INCREASE("2", "额度提升"),
    /**
     * 额度降低
     */
    DECREASE("3", "额度降低"),
    /**
     * 额度失效可再次进件
     */
    INACTIVE("4", "额度失效可再次进件");
    private final String code;
    private final String msg;
}

package cn.caijiajia.channelcoreapi.constants.settlecert;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 结清证明状态
 *
 * @author liuchenglong
 * @date 2025-09-01 15:25
 */
@Getter
@AllArgsConstructor
public enum SettleCertStatusEnum {
    /**
     * ISSUING:开具中
     * ISSUED:已开具（已推送）
     */
    ISSUING("开具中"),
    ISSUED("已开具");


    /**
     * 描述
     */
    private final String desc;
}

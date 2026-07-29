package cn.caijiajia.hbloandeal.card.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: 黄昊
 * @date: 2025/12/25 3:29 PM
 * @description: 解绑卡校验结果
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UnbindCardCheckResult {

    /**
     * 是否支持解绑结果code码
     */
    private String unbindCheckCode;

    /**
     * 不支持解绑的原因
     */
    private String notSupportUnbindReason;

}

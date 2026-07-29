package cn.caijiajia.payment.common.configuration.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * cmbc代付限制
 */
@NoArgsConstructor
@Data
public class CmbcMerchPayLimitConfig {

    /**
     * 营业起始时间「格式 H:mm」
     */
    private String openTimeStart = "00:05";

    /**
     * 营业截止时间「格式 H:mm」
     */
    private String openTimeEnd = "23:50";
}

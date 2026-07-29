package cn.caijiajia.payment.common.configuration.entity;

import lombok.Data;

/**
 * 查卡bin返回的银行名称映射后的参数
 * @version 1.0.0
 * @date 2021/10/22
 */
@Data
public class CardBinBankNameMappedConfig {
    /**
     * 银行名称全称
     */
    private String bankName;
    /**
     * 银行名称简称
     */
    private String bankShortName;
    /**
     * 银行名称缩写
     */
    private String bankAbbr;

}

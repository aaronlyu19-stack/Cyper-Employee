package cn.caijiajia.accountingoperation.common.bo;

import lombok.Getter;
import lombok.Setter;

/**
 * @author : wangzhicheng
 * @create 2023/2/8 10:53 AM
 */
@Getter
@Setter
public class DefaultDebitCardBo {

    /**
     * 渠道
     */
    private String channel;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 资方
     */
    private String bank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 发卡行名称
     */
    private String bankName;

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 银行卡ID
     */
    private String cardId;
}

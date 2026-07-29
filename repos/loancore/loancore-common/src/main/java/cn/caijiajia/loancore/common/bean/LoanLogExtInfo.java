package cn.caijiajia.loancore.common.bean;

import lombok.Getter;
import lombok.Setter;

/**
 * LoanLogExtInfo
 * @program loancore
 * @description: LoanLogExtInfo
 * @author: moruihai
 * @create: 2021/02/24 16:43
 */
@Getter
@Setter
public class LoanLogExtInfo {


    private Integer instantDiscountUse;

    private String refundType;

    private Integer marketingRefundAmt;

    /**
     * 是否支持双担保
     * true表示支持，false表示不支持
     */
    private Boolean useDoubleGuarantee;

}

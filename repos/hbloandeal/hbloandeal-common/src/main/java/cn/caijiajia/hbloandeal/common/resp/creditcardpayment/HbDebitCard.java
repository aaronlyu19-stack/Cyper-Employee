package cn.caijiajia.hbloandeal.common.resp.creditcardpayment;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class HbDebitCard {

    private String bankCode;
    private String bankLogo;
    private String bankName;
    private String cardId;
    private Integer deductLimit;
    private String endColor;
    private Integer isDefault;
    private String shortCardNo;
    private String startColor;
}
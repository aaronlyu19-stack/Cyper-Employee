package cn.caijiajia.fundcore.bo.credit;

import lombok.*;

import java.util.Date;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditAccountRespExtend{
    /**
     * 账户状态
     */
    private String accountStatus;
    /**
     * uid
     */
    private String uid;
    /**
     * 授信额度
     */
    private Integer creditLimit;
    /**
     * 授信可用额度
     */
    private Integer availableLimit;
    /**
     * 可贷最大额度
     */
    private Integer canLendMaxAmount;
    private Date creditEndDate;
    private String assetId;
    private String extraInfo;
    private Integer routing;
}

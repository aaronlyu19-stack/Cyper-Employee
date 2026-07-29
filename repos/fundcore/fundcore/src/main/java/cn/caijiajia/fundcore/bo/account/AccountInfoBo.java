package cn.caijiajia.fundcore.bo.account;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountInfoBo {

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 授信额度
     */
    private Integer creditLimit;

    /**
     * 可用额度
     */
    private Integer availableLimit;

    /**
     * 当前可借最大金额
     */
    private Integer canLendMaxAmount;

    /**
     * 授信到期日
     */
    private Date creditEndDate;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 扩展信息
     */
    private String extraInfo;

    /**
     * 授信状态
     */
    private String creditStatus;

    /**
     * 账户状态
     */
    private String accountStatus;
}

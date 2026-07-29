package cn.caijiajia.payment.domain.bo.withdraw;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 收款人信息
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WithdrawPayeeInfo {

    /**
     * 收款人姓名
     */
    private String payeeName;

    /**
     * 收款人卡号
     */
    private String payeeCardNo;

    //======================以下苏商新增==============

    /**
     * 开户行名称
     */
    private String payeeBankName;

    /**
     * 开户行行号
     */
    private String bankBranchCode;

}

package cn.caijiajia.accountingoperation.common.bo;

import lombok.*;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class ChargeUpRecordRepayInfo {

    /**
     * 挂帐的银行流水号
     */
    private String bankSerial;

    /**
     * 还款渠道
     */
    private String channel;
    /**
     * 是否是线上 true线上 false线下  不确定的返回为null
     */
    @Deprecated
    private Boolean isLine;

    /**
     * 挂帐流水支付类型
     * @see cn.caijiajia.loanutil.enums.RepayTypeEnum
     */
    private String payType;

    /**
     * 本次对应销账金额
     */
    private Integer amount;

    /**
     * 分期在该挂帐记录下面还款金额的信息
     */
    @Deprecated
    private List<PlanRepayInfo> planRepayInfos;
}

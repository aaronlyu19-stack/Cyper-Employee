package cn.caijiajia.fundcore.bo.reconciliation.psbcxj;

import cn.caijiajia.fundcore.annotation.ArrayMappingBean;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ArrayMappingBean
public class PsbcRepayFileBo {
    // 渠道号
    private String channelid;

    // 合作方还款流水号
    private String requestno;

    // 中邮还款流水号
    private String localrequestno;

    // 产品编码
    private String product;

    // 贷款子账号
    private String loanaccount;

    // 还款日期 yyyy-MM-dd
    private String repaydate;

    // 还款总金额
    private String repayamount;

    // 币种
    private String currtype;

    // 总期数
    private String totperiods;

    // 本次实还本金
    private String planpaidp;

    // 本次实还息费总额
    private String planpaidt;

    // 本次实还利息
    private String planpaidi;

    // 本次实还罚息
    private String planpaidw;

    // 本次实还提前还款手续费
    private String planpaidf;

    // 本次还款开始期数
    private String repaystartp;

    // 本次还款结束期数
    private String repayendp;

    // 还款方式 1 批扣还款 2 其他还款
    private String repaytype;
}

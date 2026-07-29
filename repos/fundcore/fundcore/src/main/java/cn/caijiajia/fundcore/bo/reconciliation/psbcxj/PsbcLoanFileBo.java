package cn.caijiajia.fundcore.bo.reconciliation.psbcxj;

import cn.caijiajia.fundcore.annotation.ArrayMappingBean;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ArrayMappingBean
public class PsbcLoanFileBo {
    // 渠道号
    private String channelid;

    // 产品编码
    private String product;

    // 贷款账号
    private String loanaccount;

    // 放款日期  yyyy-MM-dd HH:mm:ss
    private String loandate;

    // 币种
    private String currtype;

    // 期数
    private String periods;

    // 还款日  DD
    private String repaydate;

    // 放款金额 元
    private String amount;

    // 贷款到期日 yyyy-MM-dd
    private String maturitydate;

    // 利率
    private String rate;

}

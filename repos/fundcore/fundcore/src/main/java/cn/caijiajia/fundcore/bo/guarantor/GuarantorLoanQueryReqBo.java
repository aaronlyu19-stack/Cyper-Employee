package cn.caijiajia.fundcore.bo.guarantor;

import lombok.Getter;
import lombok.Setter;

/**
 * 担保方放款查询请求 BO
 */
@Getter
@Setter
public class GuarantorLoanQueryReqBo {

    /** 长银放款流水号 */
    private String loanCde;

    /** 担保放款流水号 */
    private String guarLoanSeq;
}

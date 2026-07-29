package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.LoanAction;
import cn.caijiajia.loancore.common.type.LoanRegStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.util.Date;


/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/20.
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LoanRegDO extends BaseDO {
    private String org;
    private String loanRegId;
    private String exBizOrderId;
    private String custId;
    private String uid;
    private String loanAcctNo;
    private String billNo;
    private String orderId;
    private String productCd;
    private String productSubCd;
    private String businessType;
    private Integer loanPrin;
    private Integer lendingAmt;
    private Integer withdrawAmt;
    private String repayMethod;
    private LoanAction loanAction;
    private LocalDate actionDate;
    private LoanRegStatus loanRegStatus;
    private LocalDate setupDate;
    private String bank;
    private String assetId;
    private String optReason;
    private String optMemo;
    private String bankCardId;
    private String channel;

}

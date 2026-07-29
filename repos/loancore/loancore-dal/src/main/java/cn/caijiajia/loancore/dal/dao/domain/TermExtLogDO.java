package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/20.
 */
@Getter
@Setter
@ToString
public class TermExtLogDO extends BaseDO {
    private String uid;
    private String billNo;
    private String termId;
    private String adjustType;
    private String adjustId;
    private String logUnionId;
    private Integer origSchdGuarFeeIn;
    private Integer origSchdGuarFeeOut;
    private Integer preSchdTotalGuarFeeIn;
    private Integer postSchdTotalGuarFeeIn;
    private Integer preSchdTotalGuarFeeOut;
    private Integer postSchdTotalGuarFeeOut;
    private Integer preCoupGuarFeeIn;
    private Integer postCoupGuarFeeIn;
    private Integer preCoupGuarFeeOut;
    private Integer postCoupGuarFeeOut;
    private Integer preUnpaidGuarFeeIn;
    private Integer postUnpaidGuarFeeIn;
    private Integer preUnpaidGuarFeeOut;
    private Integer postUnpaidGuarFeeOut;
    private String termLogId;
    private Integer preUnAcctingInt;
    private Integer postUnAcctingInt;
    private Integer preAdjAcctingInt;
    private Integer postAdjAcctingInt;
    private Integer preAdjUnAcctingInt;
    private Integer postAdjUnAcctingInt;
    private Integer preOriAcctingInt;
    private Integer postOriAcctingInt;
    private Integer preOriUnAcctingInt;
    private Integer postOriUnAcctingInt;

}

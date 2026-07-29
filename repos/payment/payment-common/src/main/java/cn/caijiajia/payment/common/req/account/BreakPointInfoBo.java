package cn.caijiajia.payment.common.req.account;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 断点信息
 */
@Setter
@Getter
public class BreakPointInfoBo {

    /**
     * 断点标记，true：断点，需要继续查询，false：非断点不需要继续查询
     */
    private boolean breakPointFlag = Boolean.FALSE;

    /**
     * 继续查询账号
     */
    private String queryAcctNbr;

    /**
     * 交易日
     */
    private Date transDate;

    /**
     * 期望下一交易序号
     */
    private String expectNextSequence;

}

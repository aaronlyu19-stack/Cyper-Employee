package cn.caijiajia.loancore.repository.dto;

import cn.caijiajia.loancore.dal.dao.domain.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <pre>
 * 订单保存相关业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/22
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class SubLoanSaveDTO {

    /**
     * 放款入账流水号
     */
    private String exBizOrderId;

    /**
     * 借据信息
     */
    private SubLoanDO subLoan;

    /**
     * 借据日志
     */
    private SubLoanLogDO subLoanLog;

    /**
     * 借据序列
     */
    private LedgerSeqDO nextLedgerSeq;

    /**
     * 借据分期列表
     */
    private List<SubTermDO> subTermList;

    /**
     * 借据分期日志列表
     */
    private List<SubTermLogDO> subTermLogList;

    /**
     * 账务码信息
     */
    private List<LoanCodeDO> accountingCodeList;
}

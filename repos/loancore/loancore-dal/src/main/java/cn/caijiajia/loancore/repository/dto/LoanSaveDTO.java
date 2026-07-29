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
public class LoanSaveDTO {

    /**
     * 放款入账流水号
     */
    private String exBizOrderId;
    /**
     * 借据定义
     */
    private LoanDefDO loanDef;

    /**
     * 借据注册
     */
    private LoanRegDO loanReg;

    /**
     * 借据扩展
     */
    private LoanExtDO loanExt;

    /**
     * 借据交易记录
     */
    private OrderDO order;

    /**
     * 借据信息
     */
    private LoanDO loan;

    /**
     * 借据日志
     */
    private List<LoanLogDO> loanLog;

    /**
     * 借据台账序列日志
     */
    private LedgerSeqDO ledgerSeq;

    /**
     * 借据分期列表
     */
    private List<TermDO> termList;

    /**
     * 借据分期扩展列表
     */
    private List<TermExtDO> termExtDOList;

    /**
     * 借据分期扩展日志列表
     */
    private List<TermExtLogDO> termExtLogDOList;

    /**
     * 借据分期日志列表
     */
    private List<TermLogDO> termLogList;

    /**
     * 账务码信息
     */
    private List<LoanCodeDO> accountingCodeList;

    /**
     * 借据同步序列日志
     */
    private LoanSyncSeqDO loanSyncSeq;
}

package cn.caijiajia.loancore.repository.dto;

import cn.caijiajia.loancore.dal.dao.domain.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 订单还款申请相关业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/22
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayDTO {

    /**
     * 还款流水号
     */
    private String repaySerialNo;
    /**
     * 借据交易记录
     */
    private List<OrderDO> orderList;
    /**
     * 借据分期列表
     */
    private List<TermDO> termList;
    /**
     * 借据列表
     */
    private List<LoanDO> loanList;
    /**
     * 借据流水
     */
    private List<LoanLogDO> loanLogDOS;
    /**
     * 分期流水
     */
    private List<TermLogDO> termLogList;
    /**
     * 账务码
     */
    private List<LoanCodeDO> loanCodeDOS;
    /**
     * 借据变更序列
     */
    private Map<String, LedgerSeqDO> ledgerSeqDOMap;

}

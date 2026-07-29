package cn.caijiajia.loancore.repository.dto;

import cn.caijiajia.loancore.dal.dao.domain.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <pre>
 * 资金订单保存相关业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/22
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LoanFundSaveDTO {

    /**
     * 放款入账流水号
     */
    private String exBizOrderId;

    /**
     * 借据交易记录
     */
    private OrderFundDO orderFund;

    /**
     * 借据信息
     */
    private LoanFundDO loanFund;

    /**
     * 借据日志
     */
    private LoanFundLogDO loanFundLog;

    /**
     * 借据台账序列日志
     */
    private LedgerSeqFundDO ledgerSeqFund;

    /**
     * 借据分期列表
     */
    private List<TermFundDO> termFundList;

    /**
     * 借据分期日志列表
     */
    private List<TermFundLogDO> termFundLogList;

    /**
     * 账务码
     */
    private List<LoanCodeFundDO> loanCodeFundList;
}

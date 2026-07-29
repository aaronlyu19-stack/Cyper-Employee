package cn.caijiajia.loancore.repository.dto;

import cn.caijiajia.loancore.dal.dao.domain.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;

/**
 * <pre>
 * 资金订单还款申请相关业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/22
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayFundDTO {

    /**
     * 还款流水号
     */
    private String repaySerialNo;
    /**
     * 借据交易记录
     */
    private List<OrderFundDO> orderFundList;
    /**
     * 借据分期列表
     */
    private List<TermFundDO> termFundList;
    /**
     * 借据列表
     */
    private List<LoanFundDO> loanFundList;
    /**
     * 借据日志列表
     */
    private List<LoanFundLogDO> loanFundLogList;
    /**
     * 期供日志列表
     */
    private List<TermFundLogDO> termFundLogList;
    /**
     * 账务码列表
     */
    private List<LoanCodeFundDO> loanCodeList;
    /**
     * 台账事件序列列表
     */
    private List<LedgerSeqFundDO> ledgerSeqFundList;

}

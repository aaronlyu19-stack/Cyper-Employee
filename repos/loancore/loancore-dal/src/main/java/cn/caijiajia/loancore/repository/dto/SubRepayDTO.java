package cn.caijiajia.loancore.repository.dto;

import cn.caijiajia.loancore.dal.dao.domain.*;
import com.google.common.collect.Maps;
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
public class SubRepayDTO {

    /**
     * 还款流水号
     */
    private String repaySerialNo;
    /**
     * 借据分期列表
     */
    private List<SubTermDO> termList;
    /**
     * 借据列表
     */
    private List<SubLoanDO> loanList;
    /**
     * 借据流水
     */
    private List<SubLoanLogDO> loanLogDOS;
    /**
     * 分期流水
     */
    private List<SubTermLogDO> termLogList;
    /**
     * 账务码
     */
    private List<LoanCodeDO> loanCodeDOS;

    /**
     * 子序列号
     */
    Map<String, LedgerSeqDO> ledgerSeqDOMap = Maps.newHashMap();

}

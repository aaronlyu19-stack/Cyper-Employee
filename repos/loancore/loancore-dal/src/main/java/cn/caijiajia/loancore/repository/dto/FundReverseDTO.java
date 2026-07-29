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
 * 冲销申请相关业务对象
 * </pre>
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class FundReverseDTO {

    private String bizSerial;

    /**
     * 借据分期列表
     */
    private List<TermFundDO> termList;
    /**
     * 借据列表
     */
    private List<LoanFundDO> loanList;
    /**
     * 借据流水
     */
    private List<LoanFundLogDO> loanLogDOS;
    /**
     * 分期流水
     */
    private List<TermFundLogDO> termLogList;
    /**
     * 账务码
     */
    private List<LoanCodeFundDO> loanCodeDOS;
    /**
     * 借据变更序列
     */
    private Map<String, LedgerSeqFundDO> ledgerSeqDOMap;

}

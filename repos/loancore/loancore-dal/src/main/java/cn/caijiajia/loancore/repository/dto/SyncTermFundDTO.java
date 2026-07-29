package cn.caijiajia.loancore.repository.dto;

import cn.caijiajia.loancore.dal.dao.domain.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <pre>
 * 调整DTO
 * </pre>
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class SyncTermFundDTO {

    /**
     * 调整流水号
     */
    private String adjustSerialNo;
    /**
     * 借据分期列表
     */
    private List<TermFundDO> termList;
    /**
     * 借据列表
     */
    private List<LoanFundDO> loanDOList;
    /**
     * 借据事件流水
     */
    private List<LedgerSeqFundDO> ledgerSeqDOList;
    /**
     * 借据流水
     */
    private List<LoanFundLogDO> loanLogDOList;
    /**
     * 分期流水
     */
    private List<TermFundLogDO> termLogDOList;
    /**
     * 账务码
     */
    private List<LoanCodeFundDO> loanCodeDOList;

}

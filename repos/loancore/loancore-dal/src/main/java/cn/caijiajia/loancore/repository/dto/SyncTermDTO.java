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
public class SyncTermDTO {

    /**
     * 调整流水号
     */
    private String adjustSerialNo;
    /**
     * 借据分期列表
     */
    private List<TermDO> termList;
    /**
     * 借据列表
     */
    private List<LoanDO> loanDOList;
    /**
     * 借据事件流水
     */
    private List<LedgerSeqDO> ledgerSeqDOList;
    /**
     * 借据流水
     */
    private List<LoanLogDO> loanLogDOList;
    /**
     * 分期流水
     */
    private List<TermLogDO> termLogDOList;
    /**
     * 账务码
     */
    private List<LoanCodeDO> loanCodeDOList;

}

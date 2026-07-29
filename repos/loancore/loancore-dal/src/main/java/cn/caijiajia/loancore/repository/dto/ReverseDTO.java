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
 *
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ReverseDTO {

    private String bizSerial;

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

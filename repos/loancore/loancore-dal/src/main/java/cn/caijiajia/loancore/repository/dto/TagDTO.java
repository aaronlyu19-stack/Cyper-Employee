package cn.caijiajia.loancore.repository.dto;

import cn.caijiajia.loancore.dal.dao.domain.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @description: TagDTO
 * @author: zfl
 * @create: 2025-09-01 10:57
 **/
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class TagDTO {

    /**
     * 交易流水号
     */
    private String bizSerial;
    /**
     * 借据分期列表
     */
    private List<TermDO> termList;
    /**
     * 借据列表
     */
    private LoanDO loanDO;
    /**
     * 借据流水
     */
    private LoanLogDO loanLogDO;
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
    private LedgerSeqDO ledgerSeqDO;
    /**
     * 分期标签
     */
    private List<TermTagDO> termTagDOList;
    /**
     * 借据标签
     */
    private LoanTagDO loanTagDO;
}

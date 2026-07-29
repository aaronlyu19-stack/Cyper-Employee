package cn.caijiajia.loancore.loancorebatch.context;

import cn.caijiajia.loancore.dal.dao.domain.LoanCompensateDetailFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCompensateFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanFundDO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * CompensateFileContext
 * @description: 代偿文件回灌上下文
 * @author: zfl
 * @create: 2025-09-04 13:46
 **/
@Getter
@Setter
public class CompensateFileContext {
    /**
     * 文件key
     */
    private String id;

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 还款文件
     */
    private LoanCompensateFileDO loanCompensateFileDO;

    /**
     * 还款明细文件
     */
    private List<LoanCompensateDetailFileDO> loanCompensateDetailFileDOS;
    /**
     * 账务分期文件
     */
    private LoanFundDO loanFundDO;
}

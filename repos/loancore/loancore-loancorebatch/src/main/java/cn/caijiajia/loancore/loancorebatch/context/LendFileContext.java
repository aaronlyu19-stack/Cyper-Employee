package cn.caijiajia.loancore.loancorebatch.context;

import cn.caijiajia.loancore.dal.dao.domain.LoanLendFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTermFileDO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 放款文件上下文
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
public class LendFileContext {

    /**
     * 文件key
     */
    private String id;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 客户号
     */
    private String customerNo;

    /**
     * 放款文件
     */
    private LoanLendFileDO lendFileDO;

    /**
     * 账务分期文件
     */
    private List<LoanTermFileDO> loanTermFileDOList;
}

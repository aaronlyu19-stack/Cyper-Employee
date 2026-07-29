package cn.caijiajia.loancore.loancorebatch.context;

import cn.caijiajia.loancore.dal.dao.domain.LoanRepayDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTermFileDO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * 放款文件上下文
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
public class RepayFileContext {

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 还款文件
     */
    private Map<String, LoanRepayFileDO> repayFileDOMap;

    /**
     * 还款明细文件
     */
    private Map<String, List<LoanRepayDetailDO>> repayDetailMap;
    /**
     * 账务分期文件
     */
    private Map<String, List<LoanTermFileDO>> termFileDoMap;

}

package cn.caijiajia.loancore.loancorebatch.context;

import cn.caijiajia.loancore.dal.dao.domain.LoanFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLendFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTermFileDO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 账务文件上下文
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
public class LoanFileContext {

    /**
     * 账务文件key
     */
    private String id;

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 账务文件
     */
    private LoanFileDO loanFileDO;

    /**
     * 账务分期文件
     */
    private List<LoanTermFileDO> loanTermFileDOList;
}

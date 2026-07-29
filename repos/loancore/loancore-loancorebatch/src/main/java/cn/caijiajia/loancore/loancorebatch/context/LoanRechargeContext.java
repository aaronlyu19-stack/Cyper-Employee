package cn.caijiajia.loancore.loancorebatch.context;

import cn.caijiajia.loancore.dal.dao.domain.LoanFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLendFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanRepayFileDO;
import lombok.Getter;
import lombok.Setter;

/**
 * 账务文件回灌上下文
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
public class LoanRechargeContext {

    private LoanLendFileDO lendFileDO;

    private LoanFileDO loanFileDO;

    private LoanRepayFileDO repayFileDO;
}

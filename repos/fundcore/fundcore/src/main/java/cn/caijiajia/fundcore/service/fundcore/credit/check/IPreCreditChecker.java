package cn.caijiajia.fundcore.service.fundcore.credit.check;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;

public interface IPreCreditChecker {

    boolean ifCondition(String bank);

    Tuple<YesNoEnum, CreditStatusEnum> creditCheck(ProcessContext<LendTransBo> context,LendTransBo lendTransBo);

}

package cn.caijiajia.fundcore.service.standard.bindcard.individuation;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Service;

/**
 * 【省呗V2】扩展处理类
 */
@Service
public class Smyfundv2OperatorDataBaseService extends OperatorDataBaseAdapter {

    /**
     * 二次绑卡
     *
     * @param context context
     */
    @Override
    public void doBeforeTryBindCard(ProcessContext context) {
        context.addFact(DecisionInputConstant.FACT_FUND_STANDARD_RE_TRY_BIND_CARD, Boolean.TRUE);
    }

    /**
     * getBank
     *
     * @return bankEnum
     */
    @Override
    public String getBank() {
        return BankEnum.SMYFUNDV2.name();
    }
}

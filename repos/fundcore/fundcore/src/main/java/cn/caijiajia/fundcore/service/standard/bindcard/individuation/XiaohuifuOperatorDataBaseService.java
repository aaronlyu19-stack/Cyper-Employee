package cn.caijiajia.fundcore.service.standard.bindcard.individuation;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Service;

/**
 * 晓辉付扩展处理类
 * @author chenghong
 * @Date : 2025/03/28
 */
@Service
public class XiaohuifuOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Override
    public void doBeforeTryBindCard(ProcessContext context) {
        context.addFact(DecisionInputConstant.FACT_FUND_STANDARD_RE_TRY_BIND_CARD, Boolean.TRUE);
    }

    @Override
    public String getBank() {
        return BankEnum.XIAOHUIFU.name();
    }
}
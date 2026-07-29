package cn.caijiajia.fundcore.service.standard.bindcard.individuation;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Service;

/**
 * 赢小花数据操作类
 * @author liuhai
 * @Date : 2024/10/11
 */
@Service
public class YingxiaohuaOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Override
    public void doBeforeTryBindCard(ProcessContext context) {
        context.addFact(DecisionInputConstant.FACT_FUND_STANDARD_RE_TRY_BIND_CARD, Boolean.TRUE);
    }

    @Override
    public String getBank() {
        return BankEnum.YINGXIAOHUA.name();
    }
}


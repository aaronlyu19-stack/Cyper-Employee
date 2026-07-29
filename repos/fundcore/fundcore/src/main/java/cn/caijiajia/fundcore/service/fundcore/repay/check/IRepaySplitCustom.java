package cn.caijiajia.fundcore.service.fundcore.repay.check;

import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.loanutil.enums.BankEnum;

import java.util.Map;

/**
 * Created by zhanghao on 2019/6/14.
 */
public interface IRepaySplitCustom {
    Boolean canSplit(PreRepayReq repayReq, Map<String, Integer> resultMap);

    BankEnum getBank();
}

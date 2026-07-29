package cn.caijiajia.fundcore.constant.common.repay;


import cn.caijiajia.loanutil.enums.BankEnum;
import com.aliyun.openservices.shade.com.google.common.collect.Lists;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/***
 * 还款失败原因限制，针对资方当天扣款失败原因，后续还款是转为数禾代扣还是继续资方代扣， 来提高扣款成功率以及资方代扣率
 */
public class RepayFailMessageLimitConst {
    // key -> bank, value -> failMessage
    private static ConcurrentHashMap<String, List<String>> repayFailMessageLimitMap = new ConcurrentHashMap();

    public static final String BALANCE_NOT_ENOUGH = "账户余额不足";

    public static final String REPAY_NOT_EXIST = "还款信息不存在";

    static {
        repayFailMessageLimitMap.put(BankEnum.XWYH.name(), Lists.newArrayList(BALANCE_NOT_ENOUGH, REPAY_NOT_EXIST));
    }

    public static ConcurrentHashMap<String, List<String>> getRepayFailMessageLimitMap() {
        return repayFailMessageLimitMap;
    }
}

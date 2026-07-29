package cn.caijiajia.fundcore.service.fundcore.repay.message;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;

/**
 * 还款成功处理接口
 *
 * @Author wangjingyuan
 * @Date 2019-08-20 17:12
 * @Version 1.0
 **/
public interface IRepaySuccessService {

    void handleRepaySuccessInfo(RepaySuccessInfo repaySuccessInfo);
}

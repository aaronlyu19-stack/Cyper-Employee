package cn.caijiajia.channelcore.service.common.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 17:07
 */
public interface IRepayResultService {
    String getCreditChannel();

    void repayResultNotify( RepayOrder repayOrder);

    void getAndDealLendResult(ResultHandleJobParams params);
}

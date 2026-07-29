package cn.caijiajia.channelcore.service.common.lend;

import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.service.Lend;

/**
 * @author wuxiaoxing
 * @date 2022/11/2 15:04
 */
public interface ILendResultService extends Lend {
    String getCreditChannel();

    void dealLendResult(LendResultRabbitMqRequest request);

    void lendAuditResultNotify(String serial,String channel);

    void getAndDealLendResult(ResultHandleJobParams params );
}

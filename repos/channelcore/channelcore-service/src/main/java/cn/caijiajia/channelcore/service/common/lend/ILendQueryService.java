package cn.caijiajia.channelcore.service.common.lend;

import cn.caijiajia.channelcore.service.Lend;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.loan.common.bo.OrdersInfo;

public interface ILendQueryService extends Lend {

    OrdersInfo lendQuery(LendQueryReq lendQueryReq);

}

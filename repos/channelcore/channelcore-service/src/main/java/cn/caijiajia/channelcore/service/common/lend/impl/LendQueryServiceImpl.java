package cn.caijiajia.channelcore.service.common.lend.impl;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;

@Service
public class LendQueryServiceImpl implements ILendQueryService {

    @Resource
    private LoanDelegator loanDelegator;

    @Override
    public OrdersInfo lendQuery(LendQueryReq lendQueryReq) {
        List<String> orderNoList = new ArrayList<>();
        orderNoList.add(lendQueryReq.getOrderNo());
        //查询该用户是否存在未还清订单
        StageOrdersResp stageOrderInfoResp = loanDelegator.getOrdersInfo(lendQueryReq.getUid(), null, orderNoList, true);
        if (stageOrderInfoResp != null && !CollectionUtils.isEmpty(stageOrderInfoResp.getOrdersInfoList())) {
            return stageOrderInfoResp.getOrdersInfoList().get(0);
        }
        return null;
    }
}

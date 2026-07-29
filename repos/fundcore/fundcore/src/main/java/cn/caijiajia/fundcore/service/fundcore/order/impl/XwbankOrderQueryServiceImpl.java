package cn.caijiajia.fundcore.service.fundcore.order.impl;

import cn.caijiajia.bankgateway.common.bo.GetOrderInfoBo;
import cn.caijiajia.bankgateway.common.req.GetLoanReceiptReq;
import cn.caijiajia.bankgateway.common.resp.QueryOrderStatusResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.req.GetStageOrderReqEx;
import cn.caijiajia.fundcore.bo.fundcorebo.req.QueryTradeReqEx;
import cn.caijiajia.fundcore.service.fundcore.order.IOrderQueryService;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author admin
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.XWBANK)
public class XwbankOrderQueryServiceImpl implements IOrderQueryService {


    @Autowired
    private OrderQueryService orderQueryService;

    @Autowired
    private ZyxfbankOrderQueryService zyxfbankOrderQueryService;


    @Override
    public BankStageOrderBo getStageOrder(GetStageOrderReqEx getStageOrderReq) {
        return orderQueryService.getStageOrder(getStageOrderReq);
    }

    @Override
    public Map<String, Object> queryTradeStatus(QueryTradeReqEx req) throws Exception {
        return zyxfbankOrderQueryService.queryTradeStatus(req);
    }

    @Override
    public BankStageOrderBo getStageOrder(GetLoanReceiptReq loanReceiptReq) {
        return orderQueryService.getStageOrder(loanReceiptReq);
    }

    @Override
    public QueryOrderStatusResp getOrderInfos(GetOrderInfoBo getOrderInfoBo) {
        return orderQueryService.getOrderInfos(getOrderInfoBo);
    }

    @Override
    public Map<String, Object> queryLendOrder(String orderNo) {
        return zyxfbankOrderQueryService.queryLendOrder(orderNo);
    }
}
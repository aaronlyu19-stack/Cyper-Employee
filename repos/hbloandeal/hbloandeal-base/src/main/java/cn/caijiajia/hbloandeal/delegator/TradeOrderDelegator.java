package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.tradeorder.common.req.negotiate.NegotiatePlanQueryReq;
import cn.caijiajia.tradeorder.common.req.stageorder.DcpStageOrderPlanQueryReq;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.negotiate.NegotiatePlanQueryResp;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import cn.caijiajia.tradeorder.common.resp.view.DcpPendingPlanQueryByOrderResp;
import cn.caijiajia.tradeorder.common.resp.view.PendingPlanQueryResp;
import cn.caijiajia.tradeorder.common.resp.view.dom.PendingBillDom;
import cn.caijiajia.tradeorder.feignclient.TradeViewFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Slf4j
@Component
public class TradeOrderDelegator {
    @Autowired
    private TradeOrderFeignClient tradeOrderFeignClient;

    @Autowired
    private TradeViewFeignClient tradeViewFeignClient;

    public List<StagePlanDom> queryStagePlan(StagePlanQueryReq req) {
        List<StagePlanDom> stagePlanDomList = tradeOrderFeignClient.queryStagePlan(req);
        if (stagePlanDomList.stream().anyMatch(stagePlanDom -> BooleanUtils.isTrue(stagePlanDom.isDownGrading()))) {
            throw new CjjClientException(ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_CODE, ErrorResponseConstants.GET_ORDER_FROM_BANKGATEWAY_ERR_MSG);
        }
        return stagePlanDomList;
    }

    /**
     * 获取协商还款计划
     *
     * @param negotiatePlanQueryReq
     * @return
     */
    public NegotiatePlanQueryResp queryNegotiatePlanVo(NegotiatePlanQueryReq negotiatePlanQueryReq) {
        NegotiatePlanQueryResp negotiatePlanQueryResp = tradeViewFeignClient.getNegotiateRepayPlan(negotiatePlanQueryReq);
        if (Objects.nonNull(negotiatePlanQueryResp) && Objects.nonNull(negotiatePlanQueryResp.getNegotiatePlanVo()) && CollectionUtils.isNotEmpty(negotiatePlanQueryResp.getNegotiatePlanVo().getNegotiateStagePlanList())) {
            return negotiatePlanQueryResp;
        }
        return null;
    }


    /**
     * 获取DCP待还账期 by订单维度
     */
    public DcpPendingPlanQueryByOrderResp queryDcpPendingBillByOrder(DcpStageOrderPlanQueryReq dcpStageOrderPlanQueryReq) {
        DcpPendingPlanQueryByOrderResp dcpPendingPlanQueryByOrderResp = tradeViewFeignClient.getDcpPendingByOrder(dcpStageOrderPlanQueryReq);
        if (Objects.nonNull(dcpPendingPlanQueryByOrderResp) && CollectionUtils.isNotEmpty(dcpPendingPlanQueryByOrderResp.getPendingBillDomList())) {
            return dcpPendingPlanQueryByOrderResp;
        }
        return null;
    }
}

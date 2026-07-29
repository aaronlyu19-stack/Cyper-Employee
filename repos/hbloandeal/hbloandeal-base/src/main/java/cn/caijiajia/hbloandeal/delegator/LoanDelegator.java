package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.loan.common.req.repay.RepaymentMsgReq;
import cn.caijiajia.loan.common.resp.order.StageOrderResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.Resp.StageOrderInfoResp;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by zhangrong on 17/2/8.
 */
@Component
public class LoanDelegator {

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClient;

    /**
     * 获取订单信息(可包括stagePlan)
     */
    public Map<String, Object> getOrders(String uid, List<String> businessType, String orderNo, String includePlan) {
        Map<String, String> param = obtainParam(uid, businessType, orderNo, includePlan);
        return loanFeignClient.getStageOrders(
                param.get("uid"),
                param.get("orderNo"),
                Lists.newArrayList(String.valueOf(param.get("businessTypes")).split(",")),
                null,
                Boolean.valueOf(param.get("includePlan")),
                null,
                null,
                null,
                null
        );
    }

    public StageOrderInfoResp getOrders(String uid, List<String> businessTypeList, String orderNo, boolean includePlan) {
        Map<String, String> param = obtainParam(uid, businessTypeList, orderNo, String.valueOf(includePlan));
        Map<String, Object> orders = loanFeignClient.getStageOrders(
                param.get("uid"),
                param.get("orderNo"),
                Lists.newArrayList(String.valueOf(param.get("businessTypes")).split(",")),
                null,
                Boolean.valueOf(param.get("includePlan")),
                null,
                null,
                null,
                null
        );
        if (MapUtils.isEmpty(orders)) {
            return null;
        }
        return JSON.parseObject(JSON.toJSONString(orders), StageOrderInfoResp.class);
    }

    private Map<String, String> obtainParam(String uid, List<String> businessType, String orderNo, String includePlan) {
        String businessTypes = null;
        if (CollectionUtils.isEmpty(businessType)) {
            businessTypes = Joiner.on(",").join(Lists.newArrayList(BusinessTypeEnum.BALANCE_TRANSFER.toString(), BusinessTypeEnum.CASH.toString(), BusinessTypeEnum.CREDIT_TRANSACTION.toString(), BusinessTypeEnum.TT_CASH.toString()));
        } else {
            businessTypes = Joiner.on(",").join(businessType);
        }
        Map<String, String> param = new HashMap<>();
        param.put("uid", uid);
        param.put("businessTypes", businessTypes);
        param.put("orderNo", orderNo);
        param.put("includePlan", includePlan);
        return param;
    }

    public JSONObject getBankName(String cardNo, String cardType) {
        return JSON.parseObject(JSON.toJSONString(loanFeignClient.bankName(cardNo, cardType, false)));
    }

    public StageOrderInfoResp getOrders(String uid, List<BizTypeCode> bizTypeList) {
        String bizTypes;
        if (CollectionUtils.isEmpty(bizTypeList)) {
            return null;
        } else {
            bizTypes = Joiner.on(",").join(bizTypeList);
        }
        Map<String, String> param = new HashMap<>();
        param.put("uid", uid);
        param.put("businessTypes", bizTypes);
        param.put("includePlan", "false");

        Map<String, Object> orders = loanFeignClient.getStageOrders(
                param.get("uid"),
                param.get("orderNo"),
                Lists.newArrayList(String.valueOf(param.get("businessTypes")).split(",")),
                null,
                Boolean.valueOf(param.get("includePlan")),
                null,
                null,
                null,
                null
        );
        return JSON.parseObject(JSON.toJSONString(orders), StageOrderInfoResp.class);
    }

    public void sendSplitRepaymentResultNotice(RepaymentMsgReq repaymentMsgReq) {
        loanFeignClient.sendSplitRepaymentResultNotice(repaymentMsgReq);
    }

    public void sendRepaymentResultNotice(RepaymentMsgReq repaymentMsgReq) {
        loanFeignClient.sendRepaymentResultNotice(repaymentMsgReq);
    }

    public StageOrderResp getStageOrder(String orderNo) {
        Object order = loanOrderFeignClient.getStageOrder(orderNo);
        if (order != null) {
            String stageOrder = JSONObject.toJSONString(order);
            if (StringUtils.isNotBlank(stageOrder)) {
                return JSON.parseObject(stageOrder, StageOrderResp.class);
            }
        }

        return null;
    }

    public String getOrderNo(String orderNo) {
        Object order = loanOrderFeignClient.getStageOrder(orderNo);
        if (order != null) {
            return JSONObject.toJSONString(order);
        }
        return null;
    }
}

package cn.caijiajia.paymentengine.feign.impl;

import cn.caijiajia.paymentengine.domain.bo.card.UnSettleOrderBo;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.UnSettleStageOrderResp;
import cn.caijiajia.tradeorder.feignclient.TradeViewFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 交易数据获取
 *
 * @author: wuqingwu
 * @create: 2024/12/19 16:49
 */
@Component
@Slf4j
public class TradeOrderFeignClient {

    @Autowired
    private TradeViewFeignClient tradeViewFeignClient;


    /**
     * 查询用户在贷未结清订单信息
     * @param uid 用户标识
     * @return 未结清订单
     */
    public List<UnSettleOrderBo> queryUnSettleOrderList(String uid){
        UnSettleStageOrderResp unSettleStageOrderResp = tradeViewFeignClient.queryUnSettleStageOrder(StagePlanQueryReq.builder().uid(uid).fetchPendingPlan(true).build());
        if(unSettleStageOrderResp != null && CollectionUtils.isNotEmpty(unSettleStageOrderResp.getStageOrderInfoList())){
            List<UnSettleOrderBo> unSettleOrderBos = Lists.newArrayList();
            //组装处理
            unSettleStageOrderResp.getStageOrderInfoList().forEach(orderItem -> {
                unSettleOrderBos.add(UnSettleOrderBo.builder()
                        .assetBank(orderItem.getAssetBank())
                        .assetId(orderItem.getAssetProductId())
                        .businessType(orderItem.getBusinessType())
                        .channel(orderItem.getChannel())
                        .orderNo(orderItem.getOrderNo())
                        .planStatus(orderItem.getPlanStatus())
                        .build());
            });
            return unSettleOrderBos;
        }
        return Lists.newArrayList();

    }
}

package cn.caijiajia.fundcore.service.fundcore.settlement;

import cn.caijiajia.accountsettlement.common.bo.msg.SpecialSettlementNoticeMsg;
import cn.caijiajia.fundcore.bo.trans.ISettlementTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 结清服务类
 *
 * @Author wangjingyuan
 * @Date 2019-09-26 15:26
 * @Version 1.0
 **/
@Slf4j
@Service
public class SettlementService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    /**
     * 封装结清通知消息
     *
     * @param transBo
     * @return
     */
    public SpecialSettlementNoticeMsg encapsulate(ISettlementTransBo transBo) {
        String orderNo = transBo.getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        List<SpecialSettlementNoticeMsg.StagePlan> stagePlanForSettlement = stagePlans.stream()
                .map(stagePlan -> SpecialSettlementNoticeMsg.StagePlan.builder()
                        .stage(stagePlan.getStageNo())
                        .amount(stagePlan.getPrincipal())
                        .repayDate(stagePlan.getRepayDate())
                        .build())
                .collect(toList());

        // 如果还款计划为空则设置为一条还款计划，金额为总金额
        if (stagePlanForSettlement == null || stagePlanForSettlement.size() == 0) {
            SpecialSettlementNoticeMsg.StagePlan tmp = SpecialSettlementNoticeMsg.StagePlan.builder()
                    .stage(1)
                    .amount(order.getAmount())
                    .repayDate(order.getBizDate())
                    .build();
            stagePlanForSettlement = Lists.newArrayList(tmp);
        }
        // 封装结算
        SpecialSettlementNoticeMsg specialSettlementNoticeMsg = SpecialSettlementNoticeMsg.builder()
                .orderNo(orderNo)
                .assetOrderNo(order.getLoanReceiptNo())
                .assetTransSerial(order.getTransSerial())
                .bank(transBo.getBank())
                .product(Strings.isNullOrEmpty(order.getProduct()) ? transBo.getBizType() : order.getProduct())
                .assetId(order.getAssetId())
                .sendTime(new Date())
                .stagePlanList(stagePlanForSettlement)
                .build();
        return specialSettlementNoticeMsg;
    }
}

package cn.caijiajia.hbloandeal.service.enjoypay;

import cn.caijiajia.hbloandeal.common.bo.EnjoyPaySubmitBo;
import cn.caijiajia.hbloandeal.common.enums.RepayMethodEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.repay.RepayAmountDetailService;
import cn.caijiajia.hbloandeal.service.repay.RepayTrailReqBuilder;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.service.enjoypay
 * @date:2020/3/3
 **/
@Slf4j
@Service
public class EnjoyPayRepayPrepareService {

    @Autowired
    private RepayAmountDetailService repayAmountDetailService;

    @Autowired
    private RepayTrailReqBuilder repayTrailReqBuilder;

    @Autowired
    private Configs configs;

    /**
     * 获取试算提交的bo
     *
     * @param uid
     * @param enjoyPaySubmitBo
     */
    public void buildTrialSubmitBo(String uid, EnjoyPaySubmitBo enjoyPaySubmitBo) {
        if (configs.getEnjoyPayEarlySettleSwitch() != null && configs.getEnjoyPayEarlySettleSwitch() == 1) {
            String couponId = enjoyPaySubmitBo.getPayItemList().stream().filter(payItem -> payItem.getPayType().equals(PayType.COUPON_PAY)
                    || payItem.getPayType().equals(PayType.DEDUCT_PAY))
                    .findFirst().orElse(new RepayApplySubmitReq.PayItem()).getPayInstrumentNo();
            boolean useOverPay = enjoyPaySubmitBo.getPayItemList().stream().anyMatch(payItem -> payItem.getPayType().equals(PayType.OVER_PAY));
            List<RepayTrialReq.BillRepayTrial> billRepayTrials = enjoyPaySubmitBo.getBillCycleList().stream().map(billCycle -> repayTrailReqBuilder.buildBillRepayTrial(uid, billCycle)).collect(Collectors.toList());
            RepayTrialResp enjoyPayRepayTrialResp = repayAmountDetailService.getEnjoyPayRepayTrialResp(uid, billRepayTrials, enjoyPaySubmitBo.getTotalRepayAmount());
            List<RepayTrialResp.PaymentType> paymentTypeList = enjoyPayRepayTrialResp.getPaymentTypeList().stream().filter(paymentType -> {
                // 用户没有使用优惠券，则要求内层list 中不包含COUPON_PAY数据；
                if (StringUtils.isBlank(couponId)) {
                    if (Boolean.TRUE.equals(useOverPay)) {
                        return paymentType.stream().filter(e2 -> !PayType.COUPON_PAY.equals(e2.getPayType()) && PayType.OVER_PAY.equals(e2.getPayType())).count() == 1
                                && paymentType.stream().filter(e2 -> PayType.COUPON_PAY.equals(e2.getPayType())).count() != 1;
                    } else {
                        return paymentType.stream().filter(e2 -> PayType.COUPON_PAY.equals(e2.getPayType())).count() != 1;
                    }
                }
                // 如果用于使用优惠券，要求 内层list 中包含COUPON_PAY数据，且能匹配对应的couponId；
                else {
                    return paymentType.stream().filter(e2 -> (PayType.COUPON_PAY.equals(e2.getPayType()) || PayType.DEDUCT_PAY.equals(e2.getPayType()))
                            && couponId.equals(e2.getPaymentId())).count() == 1;
                }
            }).findFirst().orElse(Lists.newArrayList());

            List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList = Lists.newArrayList();
            enjoyPayRepayTrialResp.getPlanRepayTrialList().forEach(stageRepayTrial -> stagePlanItemList.add(RepayApplySubmitReq.StagePlanItem.builder()
                    .amount(stageRepayTrial.getTotalAmount() == null ? 0 : stageRepayTrial.getTotalAmount())
                    .orderNo(stageRepayTrial.getStageOrderNo())
                    .stageOrderNo(stageRepayTrial.getStageOrderNo())
                    .stagePlanNo(stageRepayTrial.getStagePlanNo())
                    .stageNo(stageRepayTrial.getStageNo()).build()));
            enjoyPaySubmitBo.setStagePlanItemList(stagePlanItemList);

            if (CollectionUtils.isNotEmpty(paymentTypeList)) {
                enjoyPaySubmitBo.setActualRepayAmount(0);
                if (!useOverPay) {
                    Integer overPay = paymentTypeList.stream().filter(paymentType -> PayType.OVER_PAY.equals(paymentType.getPayType())).findFirst().orElse(new RepayTrialResp.PaymentType()).getPayemntAmount();
                    if (overPay != null && overPay > 0) {
                        boolean hasDebitCardPay = paymentTypeList.stream()
                                .anyMatch(paymentType -> PayType.DEBIT_CARD.equals(paymentType.getPayType()));
                        if (hasDebitCardPay) {
                            //当溢缴款金额小于还款金额时，将溢缴款金额加到储蓄卡上
                            paymentTypeList.stream().filter(paymentType -> PayType.DEBIT_CARD.equals(paymentType.getPayType())).findFirst()
                                    .ifPresent(paymentType -> paymentType.setPayemntAmount(paymentType.getPayemntAmount() + overPay));
                        } else {
                            //当溢缴款金额大于等于还款金额时，将溢缴款金额改成储蓄卡金额
                            paymentTypeList.add(RepayTrialResp.PaymentType.builder().payType(PayType.DEBIT_CARD).payemntAmount(overPay).build());
                        }
                        //移除溢缴款还款
                        paymentTypeList.removeIf(paymentType -> PayType.OVER_PAY.equals(paymentType.getPayType()));
                    }
                }
                //当微信支付时，修改支付方式
                if (RepayMethodEnum.WECHAT.name().equals(enjoyPaySubmitBo.getRepayMethod())) {
                    paymentTypeList.stream().filter(paymentType -> PayType.DEBIT_CARD.equals(paymentType.getPayType()))
                            .findFirst().ifPresent(paymentType -> paymentType.setPayType(PayType.WECHAT_PAY));
                }
                //更新各项还款方式的金额
                paymentTypeList.forEach(paymentType -> {
                    enjoyPaySubmitBo.setActualRepayAmount(enjoyPaySubmitBo.getActualRepayAmount() + paymentType.getPayemntAmount());
                    if (PayType.COUPON_PAY.equals(paymentType.getPayType()) || PayType.DEDUCT_PAY.equals(paymentType.getPayType())) {
                        enjoyPaySubmitBo.getPayItemList()
                                .stream().filter(payItem1 -> paymentType.getPaymentId().equals(payItem1.getPayInstrumentNo()))
                                .findFirst().ifPresent(payItem -> payItem.setPayAmount(paymentType.getPayemntAmount()));
                    } else {
                        enjoyPaySubmitBo.getPayItemList()
                                .stream().filter(payItem1 -> paymentType.getPayType().equals(payItem1.getPayType()))
                                .findFirst().ifPresent(payItem -> payItem.setPayAmount(paymentType.getPayemntAmount()));
                    }
                });


                if (1 == configs.getEnjoyCalcSwitch()) {
                    paymentTypeList.stream().filter(paymentType -> PayType.DEBIT_CARD.equals(paymentType.getPayType()))
                            .findFirst().ifPresent(paymentType -> paymentType.setPaymentId(enjoyPaySubmitBo.getPayInstrumentNo()));

                    // 移除hbloandeal自己组装的算费
                    List<RepayApplySubmitReq.PayItem> itemList = paymentTypeList.stream().map(paymentType -> RepayApplySubmitReq.PayItem.builder()
                            .payAmount(paymentType.getPayemntAmount())
                            .payType(paymentType.getPayType())
                            .payInstrumentNo(paymentType.getPaymentId())
                            .build()).collect(Collectors.toList());
                    log.info("还享花算费处理{}", JSON.toJSONString(itemList));
                    enjoyPaySubmitBo.setPayItemList(itemList);
                }


            }
        }
    }
}

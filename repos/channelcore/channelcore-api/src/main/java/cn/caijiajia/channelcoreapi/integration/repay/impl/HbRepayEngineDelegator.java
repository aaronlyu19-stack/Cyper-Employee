package cn.caijiajia.channelcoreapi.integration.repay.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.google.common.collect.Lists;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.card.CardBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayApplyResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQueryResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialOrderBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.repay.IRepayEngineDelegator;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplyResultReq;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import lombok.extern.slf4j.Slf4j;

/**
 * 还呗还款引擎接口
 *
 * @author: wuqingwu
 * @create: 2025/02/14 14:49
 */
@Slf4j
@Component
public class HbRepayEngineDelegator extends BaseHbDelegator implements IRepayEngineDelegator {


    @Autowired
    private RepayFeignClient repayFeignClient;


    /**
     * 调用远程还款试算
     *
     * @param bizSerial    流水号
     * @param stageOrderBO 订单信息
     * @return 试算结果
     */
    @Override
    public RepayTrialOrderBO repayTrial(String bizSerial, StageOrderBO stageOrderBO, List<Integer> stages) {
        return super.apply(() -> {
            //请求对象
            RepayTrialReq repayTrialReq = RepayTrialReq.builder()
                    .uid(stageOrderBO.getUid())
                    .bizSerial(bizSerial)
                    .repayCategory(RepayCategory.STAGE)
                    .build();
            //分期明细
            List<RepayTrialReq.StageRepayTrial> stagePlanVos = stageOrderBO.getStagePlanBos().stream()
                    .filter(stagePlanBO -> stagePlanBO.getUnpaidAmount() > 0)
                    .filter(stagePlanBO -> stages.contains(stagePlanBO.getStageNo()))
                    .map(stagePlanBO -> RepayTrialReq.StageRepayTrial.builder()
                            .stageOrderNo(stageOrderBO.getOrderNo())
                            .stagePlanNo(stagePlanBO.getStagePlanNo())
                            .stageNo(stagePlanBO.getStageNo())
                            .build()).collect(Collectors.toList());
            ValidateUtil.checkArgument(CollectionUtils.isNotEmpty(stagePlanVos), ResponseEnum.REPAY_TRIAL_ERROR, "还款试算分期为空");
            repayTrialReq.setStageRepayTrialList(stagePlanVos);
            RepayTrialResp repayTrialResp = repayFeignClient.repayTrial(repayTrialReq);
            return RepayMapping.INSTANCE.convertRepayTrialOrderBO(repayTrialResp);
        });
    }

    @Override
    public RepayApplyResultBO repaySubmit(RepaySubmitBO repaySubmitBO, RepayTrialOrderBO repayTrialOrderBO, CardBO cardBO) {
        return super.apply(() -> {
            //请求对象
            RepayApplySubmitReq applySubmitReq = RepayApplySubmitReq.builder()
                    .uid(repaySubmitBO.getUid())
                    .requestSource("channelcore")
                    .bizSerial(repaySubmitBO.getRepaySerial())
                    .repayType(RepayType.BY_STAGE_PLAN)
                    .repayWay(RepayWay.valueOf(repaySubmitBO.getRepayWay().name()))
                    .repayAmount(repayTrialOrderBO.getRepayAmount())
                    .build();
            //分期明细
            List<RepayApplySubmitReq.StagePlanItem> stagePlanItems = repayTrialOrderBO.getRepayTrialPlanList().stream().map(repayTrialPlanBO -> RepayApplySubmitReq.StagePlanItem.builder()
                    .stageOrderNo(repayTrialOrderBO.getOrderNo())
                    .stagePlanNo(repayTrialPlanBO.getStagePlanNo())
                    .stageNo(repayTrialPlanBO.getStageNo())
                    .amount(repayTrialPlanBO.getRepayAmount())
                    .build()).collect(Collectors.toList());
            applySubmitReq.setStagePlanItemList(stagePlanItems);
            //支付工具
            RepayApplySubmitReq.PayItem payItem = RepayApplySubmitReq.PayItem.builder()
                    .payAmount(repayTrialOrderBO.getRepayAmount())
                    .payType(PayType.DEBIT_CARD)
                    .payInstrumentNo(cardBO.getCardId())
                    .build();
            applySubmitReq.setPayItemList(Lists.newArrayList(payItem));
            //发起请求
            RepayApplySubmitResp applySubmitResp = repayFeignClient.repayApply(applySubmitReq);
            if (applySubmitResp == null) {
                throw new ApiBizException(ResponseEnum.REPAY_SUBMIT_ERROR);
            }
            return RepayMapping.INSTANCE.convertRepaySubmitResultBO(applySubmitResp);
        });
    }

    /**
     * 还款结果查询
     *
     * @param repaySerial 还款流水号
     * @return 还款结果
     */
    @Override
    public RepayQueryResultBO queryApplyResult(String repaySerial) {
        return super.apply(() -> {
            //请求对象
            RepayApplyResultReq applyResultReq = RepayApplyResultReq.builder().bizSerial(repaySerial).build();
            //发起请求
            RepayApplyResultResp applyResultResp = repayFeignClient.queryApplyResult(applyResultReq);
            if (applyResultResp == null || applyResultResp.getStatus() == null) {
                throw new ApiBizException(ResponseEnum.REPAY_SUBMIT_ERROR);
            }
            return RepayMapping.INSTANCE.convertRepayQueryResultBO(applyResultResp);
        });
    }

    @Override
    public RepayApplyResultBO synApplySubmit(RepayMultipleSubmitBO repayMultipleSubmitBO) {
        return null;
    }
    
    @Override
    protected String callError() {
        return CallError.CALL_REPAY_ERROR.getMsg();
    }
}

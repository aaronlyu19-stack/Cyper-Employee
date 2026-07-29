package cn.caijiajia.channelcore.service.common.repay.impl;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.repayengine.RepayengineFeignClient;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.DistributedPipelineServiceImpl;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.bo.repay.RepaySubmitReq;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepaySubmitService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.processor.pipeline.RepaySyncStatusPipeline;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.xiaoleilu.hutool.util.StrUtil;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.JOIN_SYMBOL;

@Service
public class RepaySubmitPayOffServiceImpl implements IRepaySubmitService {

    protected final Logger logger = LoggerFactory.getLogger(getClass());

    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private RepayengineFeignClient repayFeignClient;

    @Resource
    private ICardBasicService cardBasicService;

    @Resource
    private RepaySyncStatusPipeline repaySyncStatusPipeline;

    @Resource
    private IRepayBasicService repayBasicService;

    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private DistributedPipelineServiceImpl distributedPipelineService;


    @Override
    public RepayModeEnum repayMode() {
        return RepayModeEnum.PAYOFF;
    }

    @Override
    public RepayTrialResp repayTrial(RepaySubmitReq repaySubmitReq) {
        List<Integer> stages = repaySubmitReq.getStages();
        if (stages.size() == 0) {
            throw new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode(), ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getMsg());
        }

        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().serial(repaySubmitReq.getThirdOrderNo()).channel(repaySubmitReq.getChannel()).build());
        List<OrderPlanResp> orderPlanList = orderInfoResp.getPlans();

        Optional<OrderPlanResp> exceedPlanOption = orderPlanList
                .stream()
                .filter(plan -> ObjectUtils.notEqual("PAY_OFF", plan.getLendStatus())
                        && ObjectUtils.notEqual("M0", plan.getExceedStatus()))
                .findAny();
        if (exceedPlanOption.isPresent()) {
            throw new ServiceException(ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR.getCode(), ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR.getMsg());
        }
        int repayStageSize = stages.size();
        List<OrderPlanResp> expectRepayPlans = orderPlanList
                .stream()
                .filter(plan -> "LENDING".equalsIgnoreCase(plan.getLendStatus()))
                .sorted((o1, o2) -> o1.getStageNo().compareTo(o2.getStageNo()))
                .limit(repayStageSize)
                .collect(Collectors.toList());
        List<String> expectRepaySizeStageNos = expectRepayPlans
                .stream()
                .map(plan -> plan.getStageNo() + "")
                .collect(Collectors.toList());

        List<String> repaySizeStageNos = stages.stream()
                .sorted(Integer::compareTo)
                .map(String::valueOf)
                .collect(Collectors.toList());

        if (ObjectUtils.notEqual(String.join("", repaySizeStageNos), String.join("", expectRepaySizeStageNos))) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_LIST_ERROR.getCode(), ChannelBusinessErrorEnum.REPAY_LIST_ERROR.getMsg());
        }

        RepayTrialReq repayTrialReq = new RepayTrialReq();
        repayTrialReq.setUid(orderInfoResp.getUid());
        repayTrialReq.setBizSerial(UUID.randomUUID().toString());
        repayTrialReq.setRepayCategory(RepayCategory.STAGE);
        int leftAmount = expectRepayPlans.stream().mapToInt(OrderPlanResp::getLeftAmount).sum();
        repayTrialReq.setRepayAmount(leftAmount);
        repayTrialReq.setStageRepayTrialList(
                expectRepayPlans.stream()
                        .map(plan -> new RepayTrialReq.StageRepayTrial(orderInfoResp.getOrderNo(), plan.getStagePlanNo(), plan.getStageNo()))
                        .collect(Collectors.toList())
        );
        logger.info("repay_trial/v2.0.0 , {}", JSON.toJSONString(repayTrialReq));
        repaySubmitReq.setOrderNo(orderInfoResp.getOrderNo());
        return repayFeignClient.repayTrial(repayTrialReq);
    }

    @Override
    public void repaySubmit(RepaySubmitReq repaySubmitReq, RepayTrialResp repayTrialResp) {
        Integer repayAmount = repayTrialResp.getRepayAmount();
        //试算结果出来，更入账结果订单金额和innerserial
        repayBasicService.updateInnerSerialBySerialAndChannelAndOrderNo(repaySubmitReq.getRepaymentId(), repaySubmitReq.getChannel(),
                repaySubmitReq.getOrderNo(), repaySubmitReq.getInnerSerial());
        RepayApplySubmitReq repayApplySubmitReq = new RepayApplySubmitReq();
        repayApplySubmitReq.setUid(repayTrialResp.getUid());
        repayApplySubmitReq.setRequestSource(repaySubmitReq.getChannel());
        repayApplySubmitReq.setBizSerial(repaySubmitReq.getInnerSerial());
        repayApplySubmitReq.setRepayAmount(repayAmount);
        repayApplySubmitReq.setRepayType(RepayType.BY_STAGE_PLAN);
        repayApplySubmitReq.setRepayWay(repaySubmitReq.getRepayFrom());
        repayApplySubmitReq.setRepayTag(null);
        if(StringUtils.isNotBlank(repaySubmitReq.getAuthCode())){
            repayApplySubmitReq.setExtInfoMap(ImmutableMap.of("authCode",repaySubmitReq.getAuthCode(),"MANUAL_DEDUCT","MANUAL_DEDUCT_ALL"));
        }

        List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList = repayTrialResp.getPlanRepayTrialList()
                .stream()
                .map(repayTrail -> {
                    RepayApplySubmitReq.StagePlanItem stagePlanItem = new RepayApplySubmitReq.StagePlanItem();
                    stagePlanItem.setPayType(PayType.DEBIT_CARD);
                    stagePlanItem.setOrderNo(repaySubmitReq.getOrderNo());
                    stagePlanItem.setStageOrderNo(repaySubmitReq.getOrderNo());
                    stagePlanItem.setStagePlanNo(repayTrail.getStagePlanNo());
                    stagePlanItem.setStageNo(repayTrail.getStageNo());
                    stagePlanItem.setAmount(repayTrail.getPlanRepayAmount());
                    return stagePlanItem;
                })
                .collect(Collectors.toList());

        //轻资产还款分期列表待还金额处理
        LendOrderExt lendOrderExt=(LendOrderExt)HttpReqContextLocal.getArgs().get("lendOrderExt");
        if(lendOrderExt!=null && ApiBusinessTypeEnum.API_LIGHT.name().equals(lendOrderExt.getBusinessType())){
            int planSum = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(RepayTrialResp.StageRepayTrial::getPlanRepayAmount).sum();
            int diffAmount = repayTrialResp.getRepayAmount() - planSum;
            this.lightBankResetPlanInfo(stagePlanItemList,diffAmount);
        }

        repayApplySubmitReq.setStagePlanItemList(stagePlanItemList);

        RepayApplySubmitReq.PayItem payItem = new RepayApplySubmitReq.PayItem();
        // 判断该还款卡已经绑定
        CardWrapper cardWrapper = cardBasicService.getCardByCardNo(repaySubmitReq.getChannel(),repaySubmitReq.getCardNo());
        if (cardWrapper == null || cardWrapper.getCard() == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(), ChannelBusinessErrorEnum.CARD_NOT_BIND.getMsg());
        }
        payItem.setPayInstrumentNo(cardWrapper.getCard().getCardId());

        payItem.setPayType(PayType.DEBIT_CARD);

        payItem.setPayAmount(repayAmount);
        //还款场景码，用于是否发短信判定
        repayApplySubmitReq.setSceneCode(configsUtil.getChannelParam(repaySubmitReq.getChannel()).getString("sceneCode"));
        repayApplySubmitReq.setPayItemList(Lists.newArrayList(payItem));

        try {
            RepayApplySubmitResp repayApplySubmitResp=repayFeignClient.repayApply(repayApplySubmitReq);
            logger.info("提前结清还款/repay/apply_submit 返回 {} ", JSON.toJSON(repayApplySubmitResp));
            //交易结果检查
            if (null != repayApplySubmitResp) {
                RepayStatus handleStatus = repayApplySubmitResp.getStatus();
                if (RepayStatus.FAILURE.equals(handleStatus) || RepayStatus.INIT_ABORT.equals(handleStatus)) {
                    throw new ServiceException(ChannelBusinessErrorEnum.REPAY_SUBMIT_FAIL.getCode(), ChannelBusinessErrorEnum.REPAY_SUBMIT_FAIL.getMsg());
                }
            }
        } catch (HttpClientException e) {
            logger.warn(String.format("提前结清还款:提交还款失败 %s", e));
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_SUBMIT_FAIL.getCode(), ChannelBusinessErrorEnum.REPAY_SUBMIT_FAIL.getMsg());
        }
    }


    @Override
    public String repaySubmit(RepaySubmitReq repaySubmitReq) {
        List<Integer> stages = repaySubmitReq.getStages();
        if (stages.size() == 0) {
            throw new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode(), ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getMsg());
        }

        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().serial(repaySubmitReq.getThirdOrderNo()).channel(repaySubmitReq.getChannel()).build());
        List<OrderPlanResp> orderPlanList = orderInfoResp.getPlans();

        Optional<OrderPlanResp> exceedPlanOption = orderPlanList
                .stream()
                .filter(plan -> ObjectUtils.notEqual("PAY_OFF", plan.getLendStatus())
                        && ObjectUtils.notEqual("M0", plan.getExceedStatus()))
                .findAny();
        if (exceedPlanOption.isPresent()) {
            throw new ServiceException(ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR.getCode(), ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR.getMsg());
        }
        int repayStageSize = stages.size();
        List<OrderPlanResp> expectRepayPlans = orderPlanList
                .stream()
                .filter(plan -> "LENDING".equalsIgnoreCase(plan.getLendStatus()))
                .sorted((o1, o2) -> o1.getStageNo().compareTo(o2.getStageNo()))
                .limit(repayStageSize)
                .collect(Collectors.toList());
        List<String> expectRepaySizeStageNos = expectRepayPlans
                .stream()
                .map(plan -> plan.getStageNo() + "")
                .collect(Collectors.toList());

        List<String> repaySizeStageNos = stages.stream()
                .sorted(Integer::compareTo)
                .map(String::valueOf)
                .collect(Collectors.toList());

        if (ObjectUtils.notEqual(String.join("", repaySizeStageNos), String.join("", expectRepaySizeStageNos))) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_LIST_ERROR.getCode(), ChannelBusinessErrorEnum.REPAY_LIST_ERROR.getMsg());
        }

        RepayTrialReq repayTrialReq = new RepayTrialReq();
        repayTrialReq.setUid(orderInfoResp.getUid());
        repayTrialReq.setBizSerial(UUID.randomUUID().toString());
        repayTrialReq.setRepayCategory(RepayCategory.STAGE);
        int leftAmount = expectRepayPlans.stream().mapToInt(OrderPlanResp::getLeftAmount).sum();
        repayTrialReq.setRepayAmount(leftAmount);
        repayTrialReq.setStageRepayTrialList(
                expectRepayPlans.stream()
                        .map(plan -> new RepayTrialReq.StageRepayTrial(orderInfoResp.getOrderNo(), plan.getStagePlanNo(), plan.getStageNo()))
                        .collect(Collectors.toList())
        );
        logger.info("repay_trial/v2.0.0 , {}", JSON.toJSONString(repayTrialReq));
        RepayTrialResp repayTrialResp = repayFeignClient.repayTrial(repayTrialReq);

        Integer repayAmount = repayTrialResp.getRepayAmount();
        String innerSerial = UUID.randomUUID().toString();
        //试算结果出来，更入账结果订单金额和innerserial
        repaySubmitReq.setOrderNo(orderInfoResp.getOrderNo());
        repayBasicService.updateInnerSerialBySerialAndChannelAndOrderNo(repaySubmitReq.getRepaymentId(), repaySubmitReq.getChannel(), repaySubmitReq.getOrderNo(),innerSerial);
        RepayApplySubmitReq repayApplySubmitReq = new RepayApplySubmitReq();
        repayApplySubmitReq.setUid(orderInfoResp.getUid());
        repayApplySubmitReq.setRequestSource(repaySubmitReq.getChannel());
        repayApplySubmitReq.setBizSerial(innerSerial);
        repayApplySubmitReq.setRepayAmount(repayAmount);
        repayApplySubmitReq.setRepayType(RepayType.BY_STAGE_PLAN);
        repayApplySubmitReq.setRepayWay(repaySubmitReq.getRepayFrom());
        repayApplySubmitReq.setRepayTag(null);
        if(StringUtils.isNotBlank(repaySubmitReq.getAuthCode())){
            repayApplySubmitReq.setExtInfoMap(ImmutableMap.of("authCode",repaySubmitReq.getAuthCode(),"MANUAL_DEDUCT","MANUAL_DEDUCT_ALL"));
        }

        List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList = repayTrialResp.getPlanRepayTrialList()
                .stream()
                .map(repayTrail -> {
                    RepayApplySubmitReq.StagePlanItem stagePlanItem = new RepayApplySubmitReq.StagePlanItem();
                    stagePlanItem.setPayType(PayType.DEBIT_CARD);
                    stagePlanItem.setOrderNo(orderInfoResp.getOrderNo());
                    stagePlanItem.setStageOrderNo(orderInfoResp.getOrderNo());
                    stagePlanItem.setStagePlanNo(repayTrail.getStagePlanNo());
                    stagePlanItem.setStageNo(repayTrail.getStageNo());
                    stagePlanItem.setAmount(repayTrail.getPlanRepayAmount());
                    return stagePlanItem;
                })
                .collect(Collectors.toList());

        //轻资产还款分期列表待还金额处理
        LendOrderExt lendOrderExt=(LendOrderExt)HttpReqContextLocal.getArgs().get("lendOrderExt");
        if(lendOrderExt!=null && ApiBusinessTypeEnum.API_LIGHT.name().equals(lendOrderExt.getBusinessType())){
            int planSum = repayTrialResp.getPlanRepayTrialList().stream().mapToInt(RepayTrialResp.StageRepayTrial::getPlanRepayAmount).sum();
            int diffAmount = repayTrialResp.getRepayAmount() - planSum;
            this.lightBankResetPlanInfo(stagePlanItemList,diffAmount);
        }

        repayApplySubmitReq.setStagePlanItemList(stagePlanItemList);

        RepayApplySubmitReq.PayItem payItem = new RepayApplySubmitReq.PayItem();
        // 判断该还款卡已经绑定
        CardWrapper cardWrapper = cardBasicService.getCardByCardNo(repaySubmitReq.getChannel(),repaySubmitReq.getCardNo());
        if (cardWrapper == null || cardWrapper.getCard() == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(), ChannelBusinessErrorEnum.CARD_NOT_BIND.getMsg());
        }
        payItem.setPayInstrumentNo(cardWrapper.getCard().getCardId());

        payItem.setPayType(PayType.DEBIT_CARD);

        payItem.setPayAmount(repayAmount);
        //还款场景码，用于是否发短信判定
        repayApplySubmitReq.setSceneCode(configsUtil.getChannelParam(repaySubmitReq.getChannel()).getString("sceneCode"));
        repayApplySubmitReq.setPayItemList(Lists.newArrayList(payItem));

        try {
            RepayApplySubmitResp repayApplySubmitResp=repayFeignClient.repayApply(repayApplySubmitReq);
            logger.info("提前结清还款/repay/apply_submit 返回 {} ", JSON.toJSON(repayApplySubmitResp));
            //交易结果检查
            if (null != repayApplySubmitResp) {
                RepayStatus handleStatus = repayApplySubmitResp.getStatus();
                if (RepayStatus.FAILURE.equals(handleStatus) || RepayStatus.INIT_ABORT.equals(handleStatus)) {
                    throw new ServiceException(ChannelBusinessErrorEnum.REPAY_SUBMIT_FAIL.getCode(), ChannelBusinessErrorEnum.REPAY_SUBMIT_FAIL.getMsg());
                }
            }
        } catch (HttpClientException e) {
            logger.warn(String.format("提前结清还款:提交还款失败 %s", e));
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_SUBMIT_FAIL.getCode(), ChannelBusinessErrorEnum.REPAY_SUBMIT_FAIL.getMsg());
        }
        //插入还款状态轮询任务
        JSONObject facts = new JSONObject();
        facts.put("innerSerial", innerSerial);
        //插入还款状态轮询任务
        distributedPipelineService.pushPipeline(StrUtil.format("{}{}{}", repaySubmitReq.getChannel(), JOIN_SYMBOL, innerSerial),
                innerSerial, null, JSON.toJSONString(facts), repaySyncStatusPipeline);
        return innerSerial;
    }

    /**
     * 轻资产结清重置分期金额信息
     *
     * @param stagePlanItemList
     * @param diffAmount
     */
    private void lightBankResetPlanInfo(List<RepayApplySubmitReq.StagePlanItem> stagePlanItemList, int diffAmount) {
        for (RepayApplySubmitReq.StagePlanItem stageRepayInfo : stagePlanItemList) {
            if (diffAmount == 0) {
                break;
            }
            if (stageRepayInfo.getAmount() + diffAmount > 0) {
                stageRepayInfo.setAmount(stageRepayInfo.getAmount() + diffAmount);
                diffAmount = 0;
            } else {
                diffAmount = stageRepayInfo.getAmount() + diffAmount - 1;
                stageRepayInfo.setAmount(1);
            }
        }
    }
}

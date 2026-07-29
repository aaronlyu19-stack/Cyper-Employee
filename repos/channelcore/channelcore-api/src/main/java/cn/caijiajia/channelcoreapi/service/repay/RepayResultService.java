package cn.caijiajia.channelcoreapi.service.repay;

import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayWayEnum;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.repay.*;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.repay.IRepayEngineDelegator;
import cn.caijiajia.channelcoreapi.processor.repay.RepaySubmitContext;
import cn.caijiajia.channelcoreapi.repository.RepayRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.msg.PlanRepayEnhanceDetail;
import cn.caijiajia.repayengine.common.msg.RepayApplyResultMsg;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 还款结果查询
 *
 * @author: wuqingwu
 * @create: 2025/02/17 13:43
 */
@Slf4j
@Service("apiRepayResultService")
public class RepayResultService {

    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private RepaySubmitService repaySubmitService;
    @Autowired
    private RepayRecordRepository repayRecordRepository;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private ChannelConfigService channelConfigService;

    /**
     * 人工扣款还款结果拆分标记
     */
    public static final String DEDUCT_TAG_SPLIT_FACT = "DEDUCT_TAG_SPLIT_FACT";

    /**
     * 查询还款结果
     *
     * @param channel            渠道
     * @param channelRepaySerial 渠道流水号
     * @return 结果对象
     */
    public RepayQueryResultBO repayResultQuery(String channel, String channelRepaySerial) {
        RepayRecordBO repayRecordBO = repaySubmitService.queryByChannelRepaySerial(channel, channelRepaySerial);
        return convertToRepayQueryResultBO(repayRecordBO);
    }

    private RepayQueryResultBO convertToRepayQueryResultBO(RepayRecordBO repayRecordBO) {
        if (repayRecordBO == null) {
            return null;
        }
        //非终态
        if (RepayStatusEnum.isProcessing(repayRecordBO.getRepayStatus()) || RepayStatusEnum.isSubmitFailed(repayRecordBO.getRepayStatus())) {
            return RepayMapping.INSTANCE.convertRepayQueryResultBO(repayRecordBO);
        }
        //失败
        if (RepayStatusEnum.FAILED.getRepayStatus().equals(repayRecordBO.getRepayStatus().getRepayStatus())) {
            return RepayMapping.INSTANCE.convertRepayQueryResultBO(repayRecordBO)
                    .setRepayFailedAmount(repayRecordBO.getRepayAmount());
        }
        //成功
        return this.queryApplyResult(repayRecordBO);
    }

    /**
     * 查询还款结果
     *
     * @param channel           渠道
     * @param repayNotifySerial 还款通知流水号
     * @return 结果对象
     */
    public RepayQueryResultBO repayResultQueryByRepayNotifySerial(String channel, String repayNotifySerial) {
        RepayRecordBO repayRecordBO = repaySubmitService.queryByRepayNotifySerial(channel, repayNotifySerial);
        return convertToRepayQueryResultBO(repayRecordBO);
    }

    /**
     * 查询还款结果
     *
     * @param repayRecordBO 还款对象
     * @return 还款结果
     */
    @Tracking(trackingNode = TrackingNode.API_REPAY_RESULT)
    public RepayQueryResultBO queryApplyResult(@TrackingParam(method = "fillTrackingByRepayRecordBO") RepayRecordBO repayRecordBO) {
        IRepayEngineDelegator repayEngineDelegator = delegatorFactory.getDelegator(IRepayEngineDelegator.class);
        RepayQueryResultBO repayQueryResultBO = repayEngineDelegator.queryApplyResult(repayRecordBO.getRepaySerial());
        if (repayQueryResultBO == null || repayQueryResultBO.getRepayStatus() == null) {
            return null;
        }
        repayQueryResultBO.setChannelRepaySerial(repayRecordBO.getChannelRepaySerial());
        repayQueryResultBO.setChannelLoanId(repayRecordBO.getChannelLoanId());
        repayQueryResultBO.setOrderNo(repayRecordBO.getOrderNo());
        repayQueryResultBO.setUpdatedAt(repayRecordBO.getCreatedAt());
        repayQueryResultBO.setUpdateStamp(DateUtil.toEpochMilli(repayRecordBO.getUpdatedAt()));
        repayQueryResultBO.setBankCardNo(geBankCardNo(repayRecordBO.getRepayInfo()));
        repayQueryResultBO.setRepayNotifySerial(repayRecordBO.getRepayNotifySerial());
        //不为空。获取渠道订单号
        if (CollectionUtils.isNotEmpty(repayQueryResultBO.getRepayDetailList())) {
            List<String> orderList = repayQueryResultBO.getRepayDetailList().stream().map(RepayIncomeDetailBO::getOrderNo).distinct().collect(Collectors.toList());
            if (orderList.size() == 1) {
                repayQueryResultBO.getRepayDetailList().forEach(item -> item.setChannelLoanId(repayRecordBO.getChannelLoanId()));
            } else {
                //在repayengine是多订单还款时需要拆分
                List<RepayIncomeDetailBO> incomeDetailBos = repayQueryResultBO.getRepayDetailList().stream()
                        .filter(item -> Objects.equals(repayRecordBO.getOrderNo(), item.getOrderNo()))
                        .collect(Collectors.toList());
                repayQueryResultBO.setRepayAmount(repayRecordBO.getRepayAmount())
                        .setRepaySuccessAmount(repayRecordBO.getIncomeAmount())
                        .setRepayFailedAmount(Math.max(repayRecordBO.getRepayAmount() - repayRecordBO.getIncomeAmount(), 0))
                        .setRepayStatus(repayRecordBO.getRepayStatus())
                        .setPartDeduct(repayRecordBO.getRepayAmount() > repayRecordBO.getIncomeAmount() ? Indicator.Y.name() : Indicator.N.name())
                        .setRepayDetailList(incomeDetailBos);
            }

        }
        return repayQueryResultBO;
    }

    private String geBankCardNo(RepayExtendInfo repayExtendInfo) {
        return Optional.ofNullable(repayExtendInfo).map(RepayExtendInfo::getBankCardNo).orElse(null);
    }

    /**
     * 还款结果消息消费处理
     *
     * @param repayApplyResultMsg 还款结果消息对象
     */
    public void consumerRepayResult(RepayApplyResultMsg repayApplyResultMsg) {

        //非API渠道订单不处理。
        if (repayApplyResultMsg.getRepayEnhanceDetailList().stream().noneMatch
                (item -> BusinessTypeEnum.API_ASSET.equals(item.getBusinessType()) || BusinessTypeEnum.API_LIGHT.equals(item.getBusinessType()))) {
            return;
        }
        String bizFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(Method.REPAY_NOTICE.getMethod());
        List<RepayRecordBO> repayRecordBos = repaySubmitService.queryListRepayRecordByRepaySerial(repayApplyResultMsg.getRepayApplyNo());
        //API发起的还款校验
        if (CollectionUtils.isNotEmpty(repayRecordBos)) {
            //存在记录则为API渠道发起的还款流程,api主动还款每次只能还一个渠道的订单
            RepayRecordBO repayRecordBO = repayRecordBos.get(0);
            Map<String, Object> facts = new HashMap<>(2);
            bizFlowService.callBackBizFlowV2(repayRecordBO.getRepaySerial(), bizFlowKey, facts);
            return;
        }
        //非API发起的交易批扣、人工扣款等, 没有成功的入账明细，表明该交易为失败交易不处理。
        if (CollectionUtils.isEmpty(repayApplyResultMsg.getRepayDetailList())) {
            return;
        }
        //取出API订单
        List<String> orderNoList = repayApplyResultMsg.getRepayEnhanceDetailList().stream()
                .filter(item -> BusinessTypeEnum.API_ASSET.equals(item.getBusinessType()) || BusinessTypeEnum.API_LIGHT.equals(item.getBusinessType()))
                .map(PlanRepayEnhanceDetail::getOrderNo).distinct()
                .collect(Collectors.toList());
        //对入账明细过滤出API订单并按照订单分组
        Map<String, List<PlanRepayDetail>> repayDetailByOrderNoMap = repayApplyResultMsg.getRepayDetailList().stream()
                .filter(item -> orderNoList.contains(item.getOrderNo()))
                .collect(Collectors.groupingBy(PlanRepayDetail::getOrderNo, Collectors.toList()));
        //根据订单号查询接口订单明细
        List<LendRecord> lendRecordBos = lendRecordService.queryByOrderNos(null, orderNoList);
        // 获取人工扣款拆单信息
        Map<String, SplitFactBo> splitFactBoMap = getSplitFactMap(repayApplyResultMsg);
        List<RepayRecordBO> insertList = Lists.newArrayList();
        repayDetailByOrderNoMap.forEach((orderNo, planRepayDetails) -> {
            LendRecord lendRecordBO = lendRecordBos.stream().filter(item -> orderNo.equals(item.getOrderNo())).findFirst().orElse(null);
            if (lendRecordBO != null) {
                //还款分期号
                List<String> stagePlanNos = planRepayDetails.stream().map(PlanRepayDetail::getStagePlanNo).distinct().collect(Collectors.toList());
                //还款期次
                List<Integer> stageNos = repayApplyResultMsg.getRepayEnhanceDetailList().stream().filter(item -> stagePlanNos.contains(item.getStagePlanNo()))
                        .map(PlanRepayEnhanceDetail::getStage).distinct().collect(Collectors.toList());
                //订单还款总金额
                int repayAmount = planRepayDetails.stream().mapToInt(PlanRepayDetail::getRepayAmount).sum();
                RepayRecordBO repayRecordBO = new RepayRecordBO()
                        .setChannelRepaySerial(IDUtils.genUUID())
                        .setRepaySerial(repayApplyResultMsg.getBizSerial())
                        .setChannel(lendRecordBO.getChannel())
                        .setCuid(lendRecordBO.getCuid())
                        .setUid(lendRecordBO.getUid())
                        .setChannelLoanId(lendRecordBO.getChannelLoanId())
                        .setOrderNo(orderNo)
                        .setStages(stageNos)
                        .setRepayAmount(repayAmount)
                        .setIncomeAmount(repayAmount)
                        .setRepayWay(RepayWayEnum.valueOf(repayApplyResultMsg.getRepayWay().name()))
                        .setRequestSource(repayApplyResultMsg.getRequestSource())
                        .setRepayStatus(RepayStatusEnum.SUCCESS)
                        .setCode(ResponseEnum.SUCCESS)
                        .setMessage(ResponseEnum.SUCCESS.getMsg())
                        .setCreatedAt(LocalDateTime.now())
                        .setUpdatedAt(LocalDateTime.now());
                RepayConfig repayConfig = channelConfigService.getRepayConfig(lendRecordBO.getChannel());
                Indicator supportOverdueEarlySettleNotificationOne = Optional.ofNullable(repayConfig).map(RepayConfig::getSupportOverdueEarlySettleNotificationOne).orElse(Indicator.N);
                if (MapUtils.isNotEmpty(splitFactBoMap) && splitFactBoMap.containsKey(orderNo)
                        && Indicator.isTrue(supportOverdueEarlySettleNotificationOne)) {
                    SplitFactBo splitFactBo = splitFactBoMap.get(orderNo);
                    // 逾期结清一笔通知，设置扣款标识
                    RepayExtendInfo repayExtendInfo = new RepayExtendInfo();
                    repayExtendInfo.setDeductTag(splitFactBo.getDeductTag());
                    repayExtendInfo.setDependentSerial(splitFactBo.getDependentSerial());
                    repayRecordBO.setRepayInfo(repayExtendInfo);
                }
                RepayApplyResultBO repayApplyResultBO = getRepayResult(planRepayDetails, repayRecordBO);
                repayApplyResultBO.setUpdateAt(repayApplyResultMsg.getFinishedTime());
                repayRecordBO.setRepayResult(repayApplyResultBO);
                insertList.add(repayRecordBO);
            }
        });
        if (CollectionUtils.isEmpty(insertList)) {
            log.warn("根据还款结果消息查询不到对应的订单信息,无法创建还款记录,repayApplyResultMsg:{}", JSON.toJSONString(repayApplyResultMsg));
            return;
        }
        final List<RepayRecord> repayRecordList = RepayMapping.INSTANCE.convertRepayRecordList(insertList);
        repayRecordRepository.batchSave(repayRecordList);

        RepaySubmitContext repaySubmitContext = RepaySubmitContext.builder().repaySerial(repayApplyResultMsg.getBizSerial()).build();
        bizFlowService.runBizFlowV5(bizFlowKey, repayApplyResultMsg.getRepayApplyNo(), repaySubmitContext, null);
    }

    /**
     * 获取人工扣款拆单信息
     *
     * @param repayApplyResultMsg 还款结果消息
     * @return 人工扣款拆单信息 key 为订单号 value 为人工扣款拆单信息
     */
    private Map<String, SplitFactBo> getSplitFactMap(RepayApplyResultMsg repayApplyResultMsg) {
        // 拓展参数
        Map<String, String> extInfoMap = Optional.ofNullable(repayApplyResultMsg.getExtInfoMap()).orElse(Collections.emptyMap());
        if (MapUtils.isEmpty(extInfoMap)) {
            return Collections.emptyMap();
        }
        String splitFact = extInfoMap.get(DEDUCT_TAG_SPLIT_FACT);
        if (StringUtils.isBlank(splitFact)) {
            return Collections.emptyMap();
        }
        SplitFactBo splitFactBo = JSON.parseObject(splitFact, SplitFactBo.class);
        if (splitFactBo == null || CollectionUtils.isEmpty(splitFactBo.getOrderList())) {
            return Collections.emptyMap();
        }
        return splitFactBo.getOrderList().stream().collect(Collectors.toMap(item -> item, item -> splitFactBo));
    }

    /**
     * 获取还款结果
     *
     * @param planRepayDetailList 还款计划详情
     * @param repayRecordBO       还款记录
     * @return 还款结果
     */
    private RepayApplyResultBO getRepayResult(List<PlanRepayDetail> planRepayDetailList, RepayRecordBO repayRecordBO) {
        List<RepayIncomeDetailBO> repayDetailList = new ArrayList<>();
        for (PlanRepayDetail planRepayDetail : planRepayDetailList) {
            String planNo = planRepayDetail.getStagePlanNo();
            RepayIncomeDetailBO repayIncomeDetailBO = new RepayIncomeDetailBO();
            repayIncomeDetailBO.setChannelLoanId(repayRecordBO.getChannelLoanId());
            repayIncomeDetailBO.setOrderNo(repayRecordBO.getOrderNo());
            repayIncomeDetailBO.setStagePlanNo(planNo);
            repayIncomeDetailBO.setStageNo(Integer.parseInt(planNo.substring(planNo.length() - 2)) + 1);
            repayIncomeDetailBO.setRepayAmount(planRepayDetail.getRepayAmount());
            repayIncomeDetailBO.setRepayPrincipal(planRepayDetail.getPrinciple());
            repayIncomeDetailBO.setRepayInterest(planRepayDetail.getFee());
            repayIncomeDetailBO.setRepayGuaranteeFee(planRepayDetail.getWarrantyFee());
            repayIncomeDetailBO.setRepayPen(planRepayDetail.getInterest());
            repayIncomeDetailBO.setRepayPrepaymentFee(planRepayDetail.getEarlySettleFee());
            repayDetailList.add(repayIncomeDetailBO);
        }
        RepayApplyResultBO repayApplyResultBO = new RepayApplyResultBO();
        repayApplyResultBO.setBizSeries(repayRecordBO.getRepaySerial());
        repayApplyResultBO.setRepayApplyNo(repayRecordBO.getRepaySerial());
        repayApplyResultBO.setRepayStatus(repayRecordBO.getRepayStatus());
        repayApplyResultBO.setRepayAmount(repayRecordBO.getRepayAmount());
        repayApplyResultBO.setRepaySuccessAmount(repayRecordBO.getRepayAmount());
        repayApplyResultBO.setRepayFailedAmount(0);
        repayApplyResultBO.setPartDeduct(Indicator.N.name());

        repayApplyResultBO.setRepayDetailList(repayDetailList);
        return repayApplyResultBO;
    }
}

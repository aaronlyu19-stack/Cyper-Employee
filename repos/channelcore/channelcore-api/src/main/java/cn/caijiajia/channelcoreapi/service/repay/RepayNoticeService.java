package cn.caijiajia.channelcoreapi.service.repay;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.constants.loan.PlanStatus;
import cn.caijiajia.channelcoreapi.constants.repay.DeductTagEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayWayEnum;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.EventCode;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.loan.StagePlanBO;
import cn.caijiajia.channelcoreapi.domain.repay.*;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.loan.ILoanDelegator;
import cn.caijiajia.channelcoreapi.repository.RepayRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import cn.caijiajia.channelcoreapi.service.channelgw.ChannelGwService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * 还款通知服务
 *
 * @author: wuqingwu
 * @create: 2025/02/17 14:57
 */
@Slf4j
@Service("apiRepayNoticeService")
public class RepayNoticeService {

    @Autowired
    private EventProducer eventProducer;
    @Autowired
    private ChannelGwService channelGwService;
    @Autowired
    private RepayResultService repayResultService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private RepayRecordRepository repayRecordRepository;
    @Autowired
    protected RepaySubmitService repaySubmitService;

    /**
     * 推送结果短信、返现短信通知。发送event事件
     *
     * @param repayRecordBO      还款记录对象
     * @param repayQueryResultBO 结果对象
     */
    public void repayEventNotice(RepayRecordBO repayRecordBO, StageOrderBO stageOrderBO, RepayQueryResultBO repayQueryResultBO) {

        RepayResultEventBO eventBO = RepayResultEventBO.builder()
                .uid(repayRecordBO.getUid())
                .channel(repayRecordBO.getChannel())
//                .channel_group(configsUtil.getApiConfigMap(repayOrder.getChannel()))
                .productCds(stageOrderBO.getProductCd())
                .orderNo(repayRecordBO.getOrderNo())
                .repayStatus(repayRecordBO.getRepayStatus().name())
//                .failCauseForCustomer(safetyMsg)
                .repaySuccessAmount(repayQueryResultBO.getRepaySuccessAmount())
                .repayFailureAmount(repayQueryResultBO.getRepayFailedAmount())
                .reduceAmount(repayQueryResultBO.getReduceAmount())
                .rebackAmount(repayQueryResultBO.getRebackAmount())
//                .rebackChannel(repayQueryResultBO.get())
                .repayWay(repayRecordBO.getRepayWay().name())
                .businessType("API_ASSET")
                .sceneCode(repayQueryResultBO.getSceneCode())
                .build();
        //发送事件
        eventProducer.send(EventCode.USR_RPY_ACT_APIC, System.currentTimeMillis(), repayRecordBO.getUid(), eventBO);
    }

    /**
     * 还款结果推送通知
     *
     * @param repayRecordBO 还款记录对象
     */
    @Tracking(trackingNode = TrackingNode.API_REPAY_NOTIFY)
    public boolean repayResultNotify(@TrackingParam(method = "fillTrackingByRepayRecordBO") RepayRecordBO repayRecordBO, RepayConfig repayConfig) {
        // 读取还款配置
        final String channel = repayRecordBO.getChannel();
        final String repayResultNotifyUrl = repayConfig.getRepayResultNotifyUrl();
        if (StringUtils.isBlank(repayResultNotifyUrl)) {
            log.info("channel {} repayResultNotifyUrl is null -- ignore", channel);
            return true;
        }
        // 获取还款结果
        RepayQueryResultBO repayQueryResultBO = repayResultService.queryApplyResult(repayRecordBO);
        if (repayQueryResultBO != null && repayQueryResultBO.getRepayStatus().isFinishedStatus()) {
            // 构建通知对象
            RepayExtendInfo extendInfo = ObjectUtils.defaultIfNull(repayRecordBO.getRepayInfo(), new RepayExtendInfo());
            final RepayResultNotifyBO repayResultNotifyBO = this.buildRepayResultNotifyBO(repayRecordBO, repayConfig, repayQueryResultBO, extendInfo);
            // 推送渠道
            RepayResultNotifyGwResponse baseFundGwResult = channelGwService.sendMsg(channel, repayResultNotifyUrl, repayResultNotifyBO, RepayResultNotifyGwResponse.class);
            Optional.ofNullable(baseFundGwResult).ifPresent(result -> {
                extendInfo.setRepayResultNoticeCode(result.getRetCode());
                extendInfo.setRepayResultNoticeMsg(result.getRetMsg());
                extendInfo.setRepayResultNoticeStatus(result.getStatus());
                extendInfo.setOnlineRepayConvertOfflineResultNotify(result.getOnlineRepayConvertOfflineResultNotify());
            });
            // 推送失败直接返回
            if (baseFundGwResult == null || !ChannelGwStatus.SUCCESS.equals(baseFundGwResult.getStatus())) {
                return false;
            }
            // 线上部分还款通知失败需要转线下还款场景
            if (Indicator.isTrue(extendInfo.getOnlineRepayConvertOfflineResultNotify())) {
                // 还款方式设置线下还款
                repayResultNotifyBO.setRepayWay(RepayWayEnum.AO_OFFLINE.name());
                // 更换还款结果通知流水号
                String repayNotifySerial = IDUtils.genUUID();
                repaySubmitService.updateRepayNotifySerial(repayRecordBO.getId(), repayNotifySerial);
                repayRecordBO.setRepayNotifySerial(repayNotifySerial);
                repayResultNotifyBO.setRepaySerial(repayRecordBO.getRepayNotifySerial());
                // 推送渠道
                baseFundGwResult = channelGwService.sendMsg(channel, repayResultNotifyUrl, repayResultNotifyBO, RepayResultNotifyGwResponse.class);
                Optional.ofNullable(baseFundGwResult).ifPresent(result -> {
                    extendInfo.setRepayResultNoticeCode(result.getRetCode());
                    extendInfo.setRepayResultNoticeMsg(result.getRetMsg());
                    extendInfo.setRepayResultNoticeStatus(result.getStatus());
                    extendInfo.setOnlineRepayConvertOfflineResultNotify(result.getOnlineRepayConvertOfflineResultNotify());
                });
            }
            return baseFundGwResult != null && ChannelGwStatus.SUCCESS.equals(baseFundGwResult.getStatus());
        }
        return false;
    }

    /**
     * 构建还款结果推送对象
     *
     * @param repayRecordBO      还款记录对象
     * @param repayConfig        渠道配置
     * @param repayQueryResultBO 查询结果对象
     * @param extendInfo         扩展信息
     * @return 推送对象
     */
    private RepayResultNotifyBO buildRepayResultNotifyBO(RepayRecordBO repayRecordBO, RepayConfig repayConfig, RepayQueryResultBO repayQueryResultBO, RepayExtendInfo extendInfo) {
        LendRecord lendRecord = lendRecordService.queryByChannelLoanIdAndChannel(repayRecordBO.getChannelLoanId(), repayRecordBO.getChannel());
        ValidateUtil.checkArgument(lendRecord != null, ResponseEnum.LEND_RECORD_NOT_EXIST, String.format("ChannelLoanId %s lendRecord is null", repayRecordBO.getChannelLoanId()));
        RepayResultNotifyBO repayResultNotifyBO = RepayMapping.INSTANCE.convertRepayResultNotifyBO(repayQueryResultBO);
        repayResultNotifyBO.setLendSerial(Optional.ofNullable(lendRecord).map(LendRecord::getLendSerial).orElse(null));
        repayResultNotifyBO.setRepayWay(repayRecordBO.getRepayWay().name());
        repayResultNotifyBO.setRequestSource(repayRecordBO.getRequestSource());
        repayResultNotifyBO.setRepayNotifySerial(repayRecordBO.getRepayNotifySerial());
        //补充订单状态,分期信息
        StageOrderBO stageOrderInfo = getStageOrderInfo(lendRecord.getUid(), lendRecord.getOrderNo());
        if (Objects.nonNull(stageOrderInfo)) {
            repayResultNotifyBO.setOrderStatus(stageOrderInfo.getOrderStatus().name());
            repayResultNotifyBO.setStageOrderInfo(stageOrderInfo);
            Map<Integer, StagePlanBO> planMap = stageOrderInfo.getStagePlanBos().stream().collect(Collectors.toMap(StagePlanBO::getStageNo, Function.identity()));
            // 还款成功明细列表，包含了每一笔还款成功的详细信息
            List<RepayIncomeDetailBO> repayDetailList = repayResultNotifyBO.getRepayDetailList();
            ValidateUtil.checkArgument(repayDetailList != null, ResponseEnum.REPAY_DETAIL_NOT_EXIST, String.format("还款成功明细列表查询结果未明, repaySerial:%s", repayRecordBO.getRepaySerial()));
            repayDetailList.forEach(repayStage -> {
                StagePlanBO plan = planMap.get(repayStage.getStageNo());
                if (Objects.nonNull(plan)) {
                    repayStage.setPlanStatus(Optional.ofNullable(plan.getPlanStatus()).map(PlanStatus::name).orElse(null));
                    repayStage.setReduceInterest(plan.getAdjustInterest());
                    repayStage.setReduceGuaranteeFee(plan.getAdjustGuaranteeFee());
                    repayStage.setReducePen(plan.getAdjustPen());
                }
            });
            // 针对人工扣款，逾期结清拆分；当前为逾期部分时，查询并填充对应余下的结清部分
            putDeductOverDueSettleRemainPart(repayResultNotifyBO, repayRecordBO, planMap, repayConfig);
        }
        repayResultNotifyBO.setRepayResultNoticeSuccess(extendInfo.getRepayResultNoticeSuccess());
        List<DeductTagEnum> deductTagEnumList = Optional.ofNullable(repayResultNotifyBO.getDeductTagList()).orElse(new ArrayList<>());
        Optional.ofNullable(extendInfo.getDeductTag()).ifPresent(deductTagEnumList::add);
        repayResultNotifyBO.setDeductTagList(deductTagEnumList);
        // 设置渠道还款提交金额，用于推送
        repayResultNotifyBO.setChannelRepayAmount(repayRecordBO.getRepayAmount());
        return repayResultNotifyBO;
    }


    private StageOrderBO getStageOrderInfo(String uid, String orderNo) {
        ILoanDelegator loanDelegator = delegatorFactory.getDelegator(ILoanDelegator.class);
        List<StageOrderBO> stageOrderBOList = loanDelegator.getOrdersInfo(uid, Lists.newArrayList(orderNo), null, Boolean.TRUE);
        if (CollectionUtils.isNotEmpty(stageOrderBOList)) {
            return stageOrderBOList.get(0);
        }
        return null;
    }

    /**
     * 针对人工扣款，逾期结清拆分；当前为逾期部分时，查询对应余下的结清部分
     *
     * @param repayResultNotifyBO 当前还款通知对象
     * @param repayRecordBO       当前还款纪录
     * @param planMap             订单计划信息
     * @param repayConfig         还款配置
     */
    private void putDeductOverDueSettleRemainPart(RepayResultNotifyBO repayResultNotifyBO, RepayRecordBO repayRecordBO, Map<Integer, StagePlanBO> planMap, RepayConfig repayConfig) {
        final String channel = repayRecordBO.getChannel();
        // 不支持逾期结清是否一笔通知的不做处理
        Indicator supportOverdueEarlySettleNotificationOne = Optional.ofNullable(repayConfig).map(RepayConfig::getSupportOverdueEarlySettleNotificationOne).orElse(Indicator.N);
        if (!Indicator.isTrue(supportOverdueEarlySettleNotificationOne)) {
            return;
        }
        RepayExtendInfo extendInfo = ObjectUtils.defaultIfNull(repayRecordBO.getRepayInfo(), new RepayExtendInfo());
        RepayRecordBO remainSettlePart = null;
        if (Objects.equals(DeductTagEnum.O, extendInfo.getDeductTag())) {
            // 当前为逾期部分，则找出剩余结清部分
            List<RepayRecord> repayRecordList = repayRecordRepository.queryByChannelLoanIdAndChannel(channel, repayRecordBO.getChannelLoanId());
            remainSettlePart = repayRecordList.stream().map(RepayMapping.INSTANCE::convertRepayRecordBO)
                    .filter(v -> Objects.equals(repayRecordBO.getRepaySerial(),
                            Optional.ofNullable(v)
                                    .map(RepayRecordBO::getRepayInfo)
                                    .map(RepayExtendInfo::getDependentSerial)
                                    .orElse(null)))
                    .findFirst().orElse(null);
        }
        if (remainSettlePart == null) {
            return;
        }
        RepayQueryResultBO remainSettlePartResultBO = repayResultService.queryApplyResult(remainSettlePart);
        if (remainSettlePartResultBO == null || !remainSettlePartResultBO.getRepayStatus().isFinishedStatus()) {
            return;
        }
        RepayResultNotifyBO remainSettlePartNotifyBO = RepayMapping.INSTANCE.convertRepayResultNotifyBO(remainSettlePartResultBO);
        remainSettlePartNotifyBO.getRepayDetailList().forEach(repayStage -> {
            StagePlanBO plan = planMap.get(repayStage.getStageNo());
            if (Objects.nonNull(plan)) {
                repayStage.setReduceInterest(plan.getAdjustInterest());
                repayStage.setReduceGuaranteeFee(plan.getAdjustGuaranteeFee());
                repayStage.setReducePen(plan.getAdjustPen());
            }
        });
        repayResultNotifyBO.getRepayDetailList().addAll(remainSettlePartNotifyBO.getRepayDetailList());
        // 设置结清部分扣款标识
        List<DeductTagEnum> deductTagEnumList = Optional.ofNullable(repayResultNotifyBO.getDeductTagList()).orElse(new ArrayList<>());
        deductTagEnumList.add(DeductTagEnum.A);
        repayResultNotifyBO.setDeductTagList(deductTagEnumList);
    }

}

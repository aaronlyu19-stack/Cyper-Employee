package cn.caijiajia.fundcore.service.fundcore.repay.message.aibank;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.AbstractRepaySuccessService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum.LENDING;

@Slf4j
@Service
@SupportBank(BankEnum.AIBANK)
public class AibankRepaySuccessMqService extends AbstractRepaySuccessService {
    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private RepayConfigs repayConfigs;


    @Override
    protected void doAfterStagePlanPayOff(RepaySuccessInfo repaySuccessInfo) {

        log.info("doAfterStagePlanPayOff的请求参数:{}",JSONObject.toJSONString(repaySuccessInfo));
        String orderNo = repaySuccessInfo.getOrderNo();
        List<Integer> stageList = repaySuccessInfo.getStageList();

        // 已回购，不需要向对方推送还款信息流
        if (isCurrentStageOrderBuyBack(orderNo, stageList)) {
            log.info("订单={}已回购,无需推送给资方", orderNo);
            return;
        }
        // 已申请过还款
        if (isCrtRepayTransLog(orderNo, stageList)) {
            log.warn("订单={}分期号={}，已申请过还款,请勿重复申请", orderNo,stageList.get(0));
            return;
        }
        // 拦截提前还款的订单
        if (isPrePayment(orderNo,stageList)){
            log.info("订单={}分期号={}，提前还款,将在还款日推送资方", orderNo,stageList.get(0));
            return;
        }

        // 还款成功的消息是一期一期的推送，所以stageList只有一个值，因此直接取第一个值即可
        StagePlan stagePlan = stagePlanService.getStagePlans(orderNo, stageList).get(0);
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());

        // 提前结清（stage_order表的hb_status=payoff）
        if (StageOrderStatus.PAY_OFF.toString().equals(stageOrder.getHbStatus()) ){

            // 拦截非最后一期的提前结清订单
            if (!stagePlan.getTotalStage().equals(stagePlan.getStageNo())){
                log.info("订单={}分期号={}，属于提前结清非最后一期订单,将会同最后一期一起推送", orderNo,stageList.get(0));
                return;
            }

            // 如果是最后一期,则将资方=lending的分期全部整合在一起进行推送
            if (stagePlan.getStageNo().compareTo(stagePlan.getTotalStage()) == 0){
                // 将要还款的分期计划
                List<StagePlan> willRepayStagePlans = stagePlanService.getStagePlanByStageOrderNo(orderNo).stream()
                        .filter(allStagePlan -> allStagePlan.getFundStatus().equals(LENDING.toString()))
                        .sorted(Comparator.comparingLong(StagePlan::getStageNo))
                        .collect(Collectors.toList());

                // 将要还款的分期号
                List<Integer> willRepayStages = willRepayStagePlans.stream().map(StagePlan::getStageNo).sorted().collect(Collectors.toList());
                if (CollectionUtils.isEmpty(willRepayStages)){
                    log.warn("将要还款的分期号为空,订单号:{},分期号:{}",orderNo,stageList.get(0));
                    return;
                }

                // 将所有将要还款的分期号设置给StageList
                repaySuccessInfo.setStageList(willRepayStages);
            }

        }

        // 创建还款日志流水
        crtRepayTransLog(repaySuccessInfo, TransType.REPAY);

        // 向资方推送还款通知
        crtRepayBizFlowTask(repaySuccessInfo);
    }


    /**
     * 创建还款日志流水
     * @param repaySuccessInfo
     * @param transType
     */
    public void crtRepayTransLog(RepaySuccessInfo repaySuccessInfo, TransType transType) {
        // 拼接transLog表的还款bizSerial
        int endNo = repaySuccessInfo.getStageList().size() - 1;
        String bizSerial = repaySuccessInfo.getOrderNo() + repaySuccessInfo.getStageList().get(endNo) + "-" + repaySuccessInfo.getStageList().get(endNo);
        TransLogExample example = new TransLogExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        List<TransLog> transLogs = transLogMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(transLogs)) {
            TransLog transLog = new TransLog();
            transLog.setTransSerial(UUID.randomUUID().toString());
            transLog.setBizSerial(bizSerial);
            transLog.setUid(repaySuccessInfo.getUid());
            transLog.setStageOrderNo(repaySuccessInfo.getOrderNo());
            transLog.setTransType(transType.name());
            transLog.setSubTransType(transType.name());
            transLog.setResult(TransResultStatus.UNKNOWN.toString());
            transLog.setBank(repaySuccessInfo.getBank().name());
            transLog.setDeductChannel(RepayChannelEnum.PAYMENT.toString());
            transLog.setBeginStage(repaySuccessInfo.getStageList().get(0));
            transLog.setEndStage(repaySuccessInfo.getStageList().get(endNo));
            this.transLogService.insertSelective(transLog);
        }
    }

    /**
     * 判断当前还款订单是否已经申请过还款
     * @param stageOrderNo
     * @param stagePlanNos
     * @return true 不为空，表示申请过   false 为空，表示未申请过
     */
    public boolean isCrtRepayTransLog(String stageOrderNo, List<Integer> stagePlanNos) {
        // 拼接transLog表的还款bizSerial
        String bizSerial =stageOrderNo + stagePlanNos.get(stagePlanNos.size()-1) + "-" + stagePlanNos.get(stagePlanNos.size()-1);
        // 查询transLog表是否存在还款记录 如果存在，表明已经创建过还款业务流
        TransLogExample example = new TransLogExample();
        example.createCriteria().andStageOrderNoEqualTo(stageOrderNo).andBizSerialEqualTo(bizSerial);
        List<TransLog> transLogs = transLogMapper.selectByExample(example);
        return CollectionUtils.isNotEmpty(transLogs);

    }

    /**
     * 创建还款业务流
     * @param repayInfo 还款成功信息
     */
    public void crtRepayBizFlowTask(RepaySuccessInfo repayInfo) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayInfo.getOrderNo());
        List<StagePlan> repayStagePlans = stagePlanService.getStagePlans(repayInfo.getOrderNo(), repayInfo.getStageList());
        List<RepayReq.StagePlanBo> repayReqStagePlans = buildStagePlanBo(repayStagePlans);
        String bizSerial = repayStagePlans.get(0).getBizSerial();
        String bank = repayInfo.getBank().name();
        String bizKey = repayConfigs.getRepayBizkey().get(bank);
        Map<String, Object> facts = Maps.newHashMap();
        // 构建还款请求参数
        RepayReq repayReq = RepayReq.builder()
                .bank(BankEnum.AIBANK.name())
                .uid(stageOrder.getUid())
                .orderNo(repayInfo.getOrderNo())
                .stagePlans(repayReqStagePlans)
                .bizSerial(bizSerial)
                .repayTotal(repayReqStagePlans.get(0).getTotalStage())
                .cardNo(stageOrder.getLendCardNo())
                .build();
        // 构建还款上下文
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .uid(stageOrder.getUid())
                .bizSerial(bizSerial)
                .bank(bank)
                .assetId(stageOrder.getAssetId())
                .repayReq(repayReq)
                .stageNoList(repayInfo.getStageList())
                .orderNo(repayInfo.getOrderNo())
                .build();
        // 拼接还款业务流的BizSerial
        int endNo = repayInfo.getStageList().size() - 1;
        String processBizSerial = StringUtils.join(bizSerial, "-", repayInfo.getStageList().get(endNo), repayInfo.getStageList().get(endNo), "-", "_aibank_repay");
        log.info("百信银行创建还款业务流请求参数:{}",JSONObject.toJSONString(repayTransBo));
        bizFlowFactory.createBizFlow(bizKey, processBizSerial, facts, repayTransBo);
    }

    /**
     * 构建还款分期bo
     * @param stagePlans
     * @return
     */
    private List<RepayReq.StagePlanBo> buildStagePlanBo(List<StagePlan> stagePlans) {
        return stagePlans.stream().map(stagePlan -> RepayReq.StagePlanBo.builder()
                        .stageOrderNo(stagePlan.getStageOrderNo())
                        .stage(stagePlan.getStageNo())
                        .totalStage(stagePlan.getTotalStage())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 当前订单是否被回购
     * @param stageOrderNo 订单号
     * @param stageNos     期数
     * @return true：回购
     */
    private boolean isCurrentStageOrderBuyBack(String stageOrderNo, List<Integer> stageNos) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(stageOrderNo, stageNos);
        // 1.已进行还款对账，那么还款对账打标后分期状态的isMargin字段的值为1，表明该笔订单已经被回购
        long marginCount = stagePlans.stream()
                .filter(stagePlan -> stagePlan.getIsMargin() == null ? false : stagePlan.getIsMargin())
                .count();
        if (marginCount >= 1) {
            return true;
        }

        // 2.未进行还款对账，那么就判断当前订单未还分期中,最小的待还分期的repayDate+回购日是否在当前时间之前
        List<StagePlan> allStagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        StagePlan firstStagePlan = allStagePlans.stream()
                .filter(stagePlan -> StagePlanStatusEnum.LENDING.name().equals(stagePlan.getFundStatus()))
                .min(Comparator.comparing(StagePlan::getStageNo))
                .orElse(null);
        if (Optional.ofNullable(firstStagePlan).isPresent()) {
            Date repayDate = firstStagePlan.getRepayDate();
            return new DateTime().isAfter(new DateTime(repayDate).plusDays(50));
        }
        return false;
    }


    /**
     * 判断是否为提前还款
     * a.当前分期不是最后一期
     * b.分期计划表还呗状态=PAY_OFF
     * c.分期计划表资方状态=LENDING
     * d.分期计划表repayDate在当前日期之后
     * @param stageOrderNo
     * @param stageNos
     * @return true 提前还款  false 不是提前还款
     */
    public boolean isPrePayment(String stageOrderNo, List<Integer> stageNos){
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNos.get(0));
        String repayDate = DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYY_MM_DD);
        String currentDate = DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD);
        return  !stagePlan.getTotalStage().equals(stageNos.get(0))
                && BankPlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getHbStatus())
                && BankPlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus())
                && repayDate.compareTo(currentDate) > 0;
    }
}

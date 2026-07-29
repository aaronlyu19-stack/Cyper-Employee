package cn.caijiajia.fundcore.service.fundcore.repay.message.zjrcbank;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.AbstractRepaySuccessService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import io.micrometer.core.instrument.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2019-10-21.
 */
@Slf4j
@Service
@SupportBank(BankEnum.ZJRCBANK)
public class ZjrcBankRepaySuccessMqService extends AbstractRepaySuccessService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private Configs configs;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;

    private static final String INCOME_NOTIFY_TEMPLATE = "%s.REPAY.INCOME.NOTIFY";

    /**
     * 单笔分期结清后续流程，还款信息是一期一期推送过来
     *
     * @param repaySuccessInfo
     */
    @Override
    public void doAfterStagePlanPayOff(RepaySuccessInfo repaySuccessInfo) {
        if (stagePlanService.isStagePlanFundPayOff(repaySuccessInfo.getOrderNo(), repaySuccessInfo.getStageList())) {
            log.warn("ZJRCBANK还款资方结果已处理，不推信息流：{}" + JSONObject.toJSONString(repaySuccessInfo));
            return;
        }
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repaySuccessInfo.getOrderNo(), repaySuccessInfo.getStageList());
        createRepayTransLog(stagePlans, repaySuccessInfo, false);
    }

    //创建transLog
    public void createRepayTransLog(List<StagePlan> stagePlanList, RepaySuccessInfo repaySuccessInfo, boolean isMargin) {
        List<Integer> integerList = stagePlanList.stream().map(StagePlan::getStageNo).collect(Collectors.toList());
        Integer compensateDay = configs.getFundcoreRepayGracePeriod().get(repaySuccessInfo.getBank().name());
        for (StagePlan stagePlan : stagePlanList) {
            //代偿打标了的不用推送
            if (null != stagePlan.getIsMargin() && stagePlan.getIsMargin()) {
                continue;
            }

            //防止未打标，宽限期后还款的，直接pass
            Date repayEndDay = new DateTime(stagePlan.getRepayDate()).plusDays(compensateDay).toDate();
            if (DateUtils.compareDate(new Date(), repayEndDay) > 0 || checkIsRepayAdvance(stagePlan)) {
                continue;
            }

            String bizSerial = stagePlan.getStagePlanNo() + "_repay";
            TransLog repayLog = new TransLog();
            repayLog.setTransSerial(UUID.randomUUID().toString());
            repayLog.setBizSerial(bizSerial);
            repayLog.setUid(repaySuccessInfo.getUid());
            repayLog.setStageOrderNo(stagePlan.getStageOrderNo());
            repayLog.setBeginStage(Collections.min(integerList));
            repayLog.setEndStage(Collections.max(integerList));
            repayLog.setTransType(TranType.REPAY.toString());
            repayLog.setSubTransType(repaySuccessInfo.getBank().name() + "_" + TranType.REPAY.toString());
            repayLog.setResult(TransResultStatus.UNKNOWN.toString());
            repayLog.setBank(repaySuccessInfo.getBank().name());
            repayLog.setDeductChannel(RepayChannelEnum.PAYMENT.toString());
            //存储放款申请时间
            this.transLogService.insertSelective(repayLog);
            createZjrcBankRepayBizFlowTask(repaySuccessInfo, stagePlanList, bizSerial, stagePlan.getTotalAmount(), isMargin);
        }
    }

    /**
     * 检查是否是提前还当期，最后一期提前还属于结清
     *
     * @param stagePlan
     * @return
     */
    private boolean checkIsRepayAdvance(StagePlan stagePlan) {
        if (!repayConfigs.getGrayIncomeNotifyBanks().get(RepayCheckEnum.REPAY_ADVANCE.toString()).contains(stagePlan.getFund())
                && new Date().before(stagePlan.getRepayDate()) && !stagePlan.getStageNo().equals(stagePlan.getTotalStage())) {
            return true;
        }
        return false;
    }

    public void createZjrcBankRepayBizFlowTask(RepaySuccessInfo repayInfo, List<StagePlan> stagePlanList,
                                               String bizSerial, Integer amount, boolean isMargin) {

        String bank = repayInfo.getBank().name();
        String bsKey = repayConfigs.getRepayBizkey().get(String.format(INCOME_NOTIFY_TEMPLATE, bank));
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayInfo.getOrderNo());


        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(bank);
        List<RepayReq.StagePlanBo> stagePlans = new ArrayList<>();
        for (StagePlan plan : stagePlanList) {
            RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder()
                    .stageOrderNo(repayInfo.getOrderNo())
                    .totalStage(stageOrder.getTotalStage())
                    .stage(plan.getStageNo())
                    .build();
            stagePlans.add(stagePlanBo);
        }

        String cardNo = Optional.ofNullable(repayInfo.getExt()).map(v -> v.get("cardNo")).orElse(null);
        String ext = Optional.ofNullable(repayInfo.getExt()).map(v -> v.get("ext")).orElse(null);
        RepayReq repayReq = RepayReq.builder()
                .orderNo(stageOrder.getStageOrderNo())
                .uid(stageOrder.getUid())
                .stagePlans(stagePlans)
                .bizSerial(bizSerial)
                .cardNo(StringUtils.isBlank(cardNo) ? stageOrder.getLendCardNo() : cardNo)
                .build();
        Optional.ofNullable(ext).ifPresent(v -> repayReq.setExt(JSONObject.parseObject(v)));
        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder().assetId(stageOrder.getAssetId())
                .bizSerial(bizSerial).bank(bank).bizSupport(BizSupportEnum.REPAY)
                .repayReq(repayReq)
                .dataJson(new JSONObject().fluentPut("isIncomeNotify", true))
                .stageNoList(stagePlans.stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList()))
                .loanNo(stageOrder.getLoanReceiptNo())
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .amount(amount)
                .isMargin(isMargin)
                .settle(!isMargin && StagePlanStatusEnum.PAY_OFF.name().equals(stageOrder.getHbStatus()))
                .repayDate(Optional.ofNullable(repayInfo.getRepayTime()).orElse(new Date()))
                .build();
        Optional.ofNullable(repayInfo.getExt()).ifPresent(v -> bo.setThidPartSerial(v.get("thidPartSerial")));


        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(bizSerial);
        if (bfFlowInfoMapper.countByExample(bfFlowInfoExample) == 0) {
            bizFlowFactory.createBizFlow(bsKey, bizSerial, facts, bo);
        }
    }

    /**
     * 订单全部结清流程
     *
     * @param repaySuccessInfo
     * @param order
     */
    @Override
    protected void doAfterOrderPayOff(RepaySuccessInfo repaySuccessInfo, StageOrder order) {

    }

}

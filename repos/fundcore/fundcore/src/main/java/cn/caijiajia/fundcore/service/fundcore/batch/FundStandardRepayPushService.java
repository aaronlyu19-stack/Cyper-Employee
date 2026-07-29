package cn.caijiajia.fundcore.service.fundcore.batch;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.RepayTypeEnum.OFFLINE;

/**
 * @author liuchenglong
 * @date 2022/01/19/5:23 下午
 */
@Slf4j
@Service
public class FundStandardRepayPushService {

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private LoanIncomeInfoService loanIncomeInfoService;

    @Autowired
    private BankBizDecisionService bankBizDecisionService;

    @Autowired
    private RepayConfigs repayConfigs;

    @Autowired
    private BizFlowFactory bizFlowFactory;


    @Autowired
    private RepayDetailLogService repayDetailLogService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private JointLoanService jointLoanService;


    private static final String INCOME_NOTIFY_TEMPLATE = "%s.REPAY.INCOME.NOTIFY";


    @Transactional(rollbackFor = Exception.class)
    public void pushOfflineRepay(StagePlan stagePlan, StageOrder stageOrder) {
        List<LoanIncomeInfoLog> loanIncomeInfoLogs = loanIncomeInfoService
                .queryIncomeInfoByOrderNoAndStageNo(stagePlan.getStageOrderNo(), stagePlan.getStageNo());
        if (CollectionUtils.isEmpty(loanIncomeInfoLogs)) {
            String bizSerial = UUID.randomUUID().toString();
            recordTransLog(stagePlan, stageOrder, bizSerial, stagePlan.getTotalAmount());
            runProcess(stagePlan, stageOrder, bizSerial, null, null);
            return;
        }
        LoanIncomeInfoLog loanIncomeInfoLog = loanIncomeInfoLogs.get(0);
        String bizSerial = getBizSerial(loanIncomeInfoLog, stagePlan);
        recordTransLog(stagePlan, stageOrder, bizSerial, stagePlan.getTotalAmount());
        runProcess(stagePlan, stageOrder, bizSerial, null, null);
    }

    private String getBizSerial(LoanIncomeInfoLog loanIncomeInfoLog, StagePlan stagePlan) {
        TransLog transLog = transLogService.findTransLogByBizSerial(loanIncomeInfoLog.getBizSeiral() );
        if (Objects.isNull(transLog.getTransSerial()) || !TransType.INCOME.toString().equals(transLog.getTransType())) {
            return loanIncomeInfoLog.getBizSeiral();
        }
        if (stagePlan.getStageOrderNo().equals(transLog.getStageOrderNo()) && stagePlan.getStageNo().equals(transLog.getBeginStage())) {
            return loanIncomeInfoLog.getBizSeiral();
        }

        return UUID.randomUUID().toString();
    }

    public void recordTransLog(StagePlan stagePlan, StageOrder stageOrder, String bizSerial, Integer amount) {
        TransLog transLog = transLogService.findTransLogByBizSerial(bizSerial);
        if (Objects.nonNull(transLog.getTransSerial())) {
            log.warn("线下还款job，trans_log已存在，不推信息流：{}", JSONObject.toJSONString(stagePlan));
            return;
        }
        transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(bizSerial);
        transLog.setUid(stageOrder.getUid());
        transLog.setEndStage(stagePlan.getStageNo());
        transLog.setBeginStage(stagePlan.getStageNo());
        transLog.setAmount(amount);
        transLog.setStageOrderNo(stagePlan.getStageOrderNo());
        transLog.setTransType(TransType.INCOME.toString());
        transLog.setSubTransType(OFFLINE.name());
        transLog.setResult(TransResultStatus.UNKNOWN.toString());
        transLog.setBank(stagePlan.getFund());
        transLogService.insertSelective(transLog);
    }


    /**
     * 这里是job创建的业务流
     *
     * @param stagePlan
     * @param stageOrder
     * @param bizSerial
     * @param principal
     * @param fee
     */
    public void runProcess(StagePlan stagePlan, StageOrder stageOrder, String bizSerial, Integer principal, Integer fee) {
        String bank = stageOrder.getFund();
        String bsKey = repayConfigs.getRepayBizkey().get(String.format(INCOME_NOTIFY_TEMPLATE, bank));
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(bank);
        List<RepayReq.StagePlanBo> stagePlans = new ArrayList<>();
        RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder()
                .stageOrderNo(stageOrder.getStageOrderNo())
                .totalStage(stageOrder.getTotalStage())
                .stage(stagePlan.getStageNo())
                .principal(principal)
                .interest(0)
                .fee(fee)
                .build();
        stagePlans.add(stagePlanBo);

        JSONObject dataJson = new JSONObject();
        // 扩展字段增加是否hold账标志，和应还的时间
        dataJson.put(RepayCheckEnum.REPAY_ADVANCE.name(), true);
        dataJson.put(GwParamKeyConstant.AGREED_REPAY_DATE, stagePlan.getRepayDate());
        dataJson.put("isIncomeNotify", true); //数禾还款标示
        Date hbRepaidTimeDate = new Date();
        String hbRepaidTime = DateUtils.dateToString(hbRepaidTimeDate, DateStyle.YYYY_MM_DD_HH_MM_SS);
        JSONObject ext = new JSONObject();
        ext.put("payFinishTime", hbRepaidTime);
        ext.put("online", false);
        ext.put("multiShare", false);
        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder()
                .bizSupport(BizSupportEnum.REPAY)
                .bizSerial(bizSerial)
                .bank(bank)
                .deductChannel("PAYMENT")
                .assetId(stageOrder.getAssetId())
                .isMargin(false)
                .repayReq(RepayReq.builder()
                        .orderNo(stageOrder.getStageOrderNo())
                        .uid(stageOrder.getUid())
                        .stagePlans(stagePlans)
                        .bizSerial(bizSerial)
                        .repayTotal(stagePlan.getTotalAmount())
                        .cardNo(stageOrder.getLendCardNo())
                        .repayTypeEnum(OFFLINE)
                        .bank(bank)
                        .ext(ext)
                        .build())
                .dataJson(dataJson)
                .stageNoList(stagePlans.stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList()))
                .loanNo(stageOrder.getLoanReceiptNo())
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .settle(false)
                .repayDate(stagePlan.getHbRepaidTime())
                .transType(TransType.INCOME.name())
                .collaborativeEntity(stageOrder.getCollaborativeEntity())
                .build();

        OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(stageOrder.getId(), stageOrder.getExtend());
        bo.setJointLoan(jointLoanService.isJointLoan(orderExtendBo));
        if (BooleanUtils.isTrue(bo.getJointLoan())) {
            LendProcessParam lendProcessParam = JSONObject.parseObject(stageOrder.getRespInfo(), LendProcessParam.class);
            bo.setLeadBank(orderExtendBo.getLeadBank());
            bo.setCreditNo(lendProcessParam.getLeadBankBo().getCreditNo());
            // 试算节点、判断使用。
            facts.put("jointLoan", YesNoEnum.YES.name());
        }

        log.info("FundStandardRepayPushService,创建入账推送业务流,{},{}", bizSerial, JSONObject.toJSONString(bo));
        bizFlowFactory.createBizFlow(bsKey, bizSerial, facts, bo);
    }

    @Transactional(rollbackFor = Exception.class)
    public void pushPriFeeRepay(StagePlan stagePlan, StageOrder stageOrder) {
        List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetailLogByOrderNoAndStageNo(stagePlan.getStageOrderNo(), stagePlan.getStageNo());
        if (CollectionUtils.isNotEmpty(repayDetailLogs)) {
            int principal = repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrinciple).sum();
            int interest = repayDetailLogs.stream().mapToInt(RepayDetailLog::getInterest).sum();
            String bizSerial = UUID.randomUUID().toString();
            recordTransLog(stagePlan, stageOrder, bizSerial, principal + interest);
            runProcess(stagePlan, stageOrder, bizSerial, principal, interest);
        }

    }

}

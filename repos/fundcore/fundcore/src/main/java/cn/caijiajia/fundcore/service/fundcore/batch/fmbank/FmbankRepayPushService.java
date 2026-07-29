package cn.caijiajia.fundcore.service.fundcore.batch.fmbank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RepayPlanMode;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.RepayDetailLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.RepayTypeEnum.OFFLINE;

@Slf4j
@Service
public class FmbankRepayPushService extends LimitQueryService {
    @Autowired
    private StageOrderService stageOrderService;
    @Resource
    private BizFlowFactory bizFlowFactory;
    @Resource
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private RepayDetailLogMapper repayDetailLogMapper;
    @Autowired
    private LoanIncomeInfoService loanIncomeInfoService;
    @Autowired
    private StagePlanService stagePlanService;
    private final static String REAPY_TRANS_TYPE = "INCOME";
    private final static String REAPY_PUSH_BS_KEY = "fundcore_repay_repair_process";
    private final static String FMBANK_ZSPH_36 = "FMBANK_ZSPH_36";

    @Override
    public Integer getCount(Date date) {
        return transLogService.countByExample(createTransLogExample(date));
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        TransLogExample transLogExample = createTransLogExample(date);
        transLogExample.setOrderByClause("id limit " + begin + "," + limit);
        List<TransLog> transLogs = transLogService.selectTransLogs(transLogExample);
        transLogs.forEach(this::repayPush);
    }

    private TransLogExample createTransLogExample(Date beginDate) {
        TransLogExample transLogExample = new TransLogExample();
        if (DbKeyThreadlocalStore.getBankThreadLocal().equals(BankEnum.FMBANK.name())) {
            transLogExample.createCriteria()
                    .andCreatedAtGreaterThan(beginDate)
                    .andTransTypeEqualTo(REAPY_TRANS_TYPE)
                    .andResultEqualTo(StatusEnum.SUCCESS.name())
                    .andAssetIdEqualTo(FMBANK_ZSPH_36);
        } else {
            transLogExample.createCriteria()
                    .andCreatedAtGreaterThan(beginDate)
                    .andTransTypeEqualTo(REAPY_TRANS_TYPE)
                    .andResultEqualTo(StatusEnum.SUCCESS.name())
                    .andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        }
        return transLogExample;
    }

    @Override
    public Integer limit() {
        return 100;
    }

    public void execute(Date date) {
        execute0(date);
    }

    public void executeTwo(String stageOrderNo) {
        if (StringUtils.isNotEmpty(stageOrderNo)) {
            List<StagePlan> stagePlans = stagePlanService.queryStagePlanByOrderWithBLOBs(stageOrderNo);
            if (CollectionUtils.isNotEmpty(stagePlans)) {
                List<Integer> stageNos = stagePlans.stream().filter(stagePlan -> stagePlan.getFundStatus().equals(StagePlanStatusEnum.LENDING.name())).map(StagePlan::getStageNo).collect(Collectors.toList());
                RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
                repayDetailLogExample.createCriteria().andStageOrderNoEqualTo(stageOrderNo)
                        .andStageNoGreaterThanOrEqualTo(Collections.min(stageNos))
                        .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
                List<RepayDetailLogWithBLOBs> repayDetailLogList = repayDetailLogMapper.selectByExampleWithBLOBs(repayDetailLogExample);
                settleRepayPush(repayDetailLogList, stageOrderNo);
            }
        }
    }

    private void settleRepayPush(List<RepayDetailLogWithBLOBs> repayDetailLogList, String stageOrderNo) {
        if (CollectionUtils.isNotEmpty(repayDetailLogList)) {
            String bizSerial = UUID.randomUUID().toString();
            List<Integer> stageNos = repayDetailLogList.stream().map(RepayDetailLogWithBLOBs::getStageNo).collect(Collectors.toList());
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            String deductChannel = stageOrder.getFund();
            List<LoanIncomeInfoLog> loanIncomeInfoLogs = loanIncomeInfoService.queryIncomeInfoByOrderNoAndStageNo(stageOrderNo, Collections.min(stageNos));
            if (CollectionUtils.isNotEmpty(loanIncomeInfoLogs)) {
                LoanIncomeInfoLog loanIncomeInfoLog = loanIncomeInfoLogs.get(0);
                if (StringUtils.isNotEmpty(loanIncomeInfoLog.getDeductChannel())) {
                    deductChannel = loanIncomeInfoLog.getDeductChannel();
                }
            }
            RepayReq repayReq = RepayReq.builder()
                    .uid(stageOrder.getUid())
                    .orderNo(stageOrderNo)
                    .stagePlans(buildStagePlans(repayDetailLogList, stageOrder))
                    .bank(stageOrder.getFund())
                    .repayTotal(getRepayTotal(repayDetailLogList))
                    .ext(null)
                    .cardNo(stageOrder.getLendCardNo())
                    .repayTypeEnum(OFFLINE)
                    .bizSerial(bizSerial)
                    .build();
            // 还款上下文
            RepayTransBo bo = RepayTransBo.builder().bizSupport(BizSupportEnum.REPAY)
                    .bizSerial(bizSerial)
                    //是否提前结清
                    .settle(true)
                    .isMargin(false)
                    .bank(stageOrder.getFund())
                    .assetId(stageOrder.getAssetId())
                    .repayReq(repayReq)
                    .deductChannel(deductChannel)
                    .orderNo(stageOrderNo)
                    .uid(stageOrder.getUid())
                    .stageNoList(stageNos)
                    .online(false)
                    .repayDate(new Date())
                    .dataJson(new JSONObject())
                    .onLineRepay(false)
                    .build();

            insertTransLog(bizSerial, stageOrder, repayDetailLogList, deductChannel);
            log.info("{}线下结清还款补推创建业务流,RepayTransBo:{}", stageOrder.getFund(), JSONObject.toJSONString(bo));
            Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(stageOrder.getFund());
            bizFlowFactory.createBizFlow(REAPY_PUSH_BS_KEY, bizSerial, facts, bo);
        }
    }

    private void repayPush(TransLog transLog) {
        //只执行单期还款的
        if (transLog.getBeginStage().equals(transLog.getEndStage())) {
            StagePlan stagePlan = stagePlanService.getStagePlan(transLog.getStageOrderNo(), transLog.getBeginStage());
            if (stagePlan != null && transLog.getAmount().equals(stagePlan.getPrincipal())) {
                String bizSerial = transLog.getBank() + "_BTREPAY_" + stagePlan.getStagePlanNo();
                RepayReq repayReq = RepayReq.builder()
                        .uid(transLog.getUid())
                        .orderNo(transLog.getStageOrderNo())
                        .stagePlans(buildStagePlans(stagePlan))
                        .bank(transLog.getBank())
                        .uid(transLog.getUid())
                        .repayTotal(stagePlan.getInterest())
                        .ext(null)
                        .cardNo(Objects.isNull(transLog.getCardNo()) ? stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo()).getLendCardNo() : transLog.getCardNo())
                        .repayTypeEnum(OFFLINE)
                        .bizSerial(bizSerial)
                        .build();
                // 还款上下文
                RepayTransBo bo = RepayTransBo.builder().bizSupport(BizSupportEnum.REPAY)
                        .bizSerial(bizSerial)
                        //是否提前结清
                        .settle(false)
                        .isMargin(false)
                        .bank(transLog.getBank())
                        .assetId(stagePlan.getAssetId())
                        .repayReq(repayReq)
                        .deductChannel(transLog.getDeductChannel())
                        .orderNo(transLog.getStageOrderNo())
                        .uid(transLog.getUid())
                        .stageNoList(Lists.newArrayList(stagePlan.getStageNo()))
                        .online(false)
                        .repayDate(new Date())
                        .dataJson(new JSONObject())
                        .build();

                if (transLog.getBank().equals(BankEnum.FMBANK.toString())) {
                    bo.setOnLineRepay(false);
                }
                insertTransLog(bizSerial, transLog, stagePlan);
                log.info("{}线下还款补推创建业务流,RepayTransBo:{}", transLog.getBank(), JSONObject.toJSONString(bo));
                Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(transLog.getBank());
                bizFlowFactory.createBizFlow(REAPY_PUSH_BS_KEY, bizSerial, facts, bo);
            }
        }
    }

    public void insertTransLog(String bizSerial, TransLog transLogRes, StagePlan stagePlan) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(transLogRes.getStageOrderNo());
        TransLog transLog = new TransLog();
        transLog.setCardNo(Objects.isNull(transLogRes.getCardNo()) ? order.getLendCardNo() : transLogRes.getCardNo());
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(bizSerial);
        transLog.setTransType(TransType.INCOME.toString());
        transLog.setStageOrderNo(transLogRes.getStageOrderNo());
        transLog.setBeginStage(stagePlan.getStageNo());
        transLog.setEndStage(stagePlan.getStageNo());
        transLog.setResult(TransResultStatus.UNKNOWN.name());
        transLog.setUid(transLogRes.getUid());
        transLog.setAmount(stagePlan.getInterest());
        transLog.setBank(transLogRes.getBank());
        transLog.setDeductChannel(transLogRes.getDeductChannel());
        transLog.setRespInfo(JSON.toJSONString(transLogRes));
        transLog.setAssetId(order.getAssetId());
        transLog.setSubTransType(OFFLINE.name());
        transLog.setCreatedAt(new Date());
        if (Objects.nonNull(transLog)) {
            transLogService.insertSelective(transLog);
        }
    }

    private List<RepayReq.StagePlanBo> buildStagePlans(StagePlan stagePlan) {
        List<RepayReq.StagePlanBo> stagePlans = Lists.newArrayList();
        stagePlans.add(RepayReq.StagePlanBo.builder()
                .stageOrderNo(stagePlan.getStageOrderNo())
                .stage(stagePlan.getStageNo()) // 期次数
                .totalStage(stagePlan.getTotalStage()) //总期数
                .principal(0) //本金
                .fee(stagePlan.getInterest()) // 利息
                .lateFee(0) // 滞纳金
                .interest(0) // 罚息
                .merchantFee(0) // 服务费
                .prePaymentFee(0) // 还款提前结清手续费
                .totalAmount(stagePlan.getInterest()) // 实还总金额
                .stagePlanMode(RepayPlanMode.PART_REPAY.name())
                .interestFree(0) // 利息减免
                .defaultInterestFree(0) // 罚息减免
                .penaltyFree(0) // 违约金减免
                // 入账没有服务费概念，核心取得也是保费减免
                .serviceChargeFree(0) // 服务费减免
                .build());
        return stagePlans;
    }

    private List<RepayReq.StagePlanBo> buildStagePlans(List<RepayDetailLogWithBLOBs> repayDetailLogList, StageOrder stageOrder) {
        List<RepayReq.StagePlanBo> stagePlans = Lists.newArrayList();
        for (RepayDetailLogWithBLOBs repayDetail : repayDetailLogList) {
            stagePlans.add(RepayReq.StagePlanBo.builder()
                    .stageOrderNo(repayDetail.getStageOrderNo())
                    .stage(repayDetail.getStageNo()) // 期次数
                    .totalStage(stageOrder.getTotalStage()) //总期数
                    .principal(repayDetail.getPrinciple()) //本金
                    .fee(repayDetail.getInterest()) // 利息
                    .lateFee(0) // 滞纳金
                    .interest(repayDetail.getFee()) // 罚息
                    .merchantFee(0) // 服务费
                    .prePaymentFee(0) // 还款提前结清手续费
                    .totalAmount(repayDetail.getRealRepayAmount()) // 实还总金额
                    .stagePlanMode(RepayPlanMode.REPAY.name())
                    .interestFree(0) // 利息减免
                    .defaultInterestFree(0) // 罚息减免
                    .penaltyFree(0) // 违约金减免
                    // 入账没有服务费概念，核心取得也是保费减免
                    .serviceChargeFree(0) // 服务费减免
                    .build());
        }
        return stagePlans;
    }

    public void insertTransLog(String bizSerial, StageOrder order, List<RepayDetailLogWithBLOBs> repayDetailLogList, String deductChannel) {
        List<Integer> stageNos = repayDetailLogList.stream().map(RepayDetailLogWithBLOBs::getStageNo).collect(Collectors.toList());
        TransLog transLog = new TransLog();
        transLog.setCardNo(order.getLendCardNo());
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(bizSerial);
        transLog.setTransType(TransType.INCOME.toString());
        transLog.setStageOrderNo(order.getStageOrderNo());
        transLog.setBeginStage(Collections.min(stageNos));
        transLog.setEndStage(Collections.max(stageNos));
        transLog.setResult(TransResultStatus.UNKNOWN.name());
        transLog.setUid(order.getUid());
        transLog.setAmount(getRepayTotal(repayDetailLogList));
        transLog.setBank(order.getFund());
        transLog.setDeductChannel(deductChannel);
        transLog.setAssetId(order.getAssetId());
        transLog.setSubTransType(OFFLINE.name());
        transLog.setCreatedAt(new Date());
        if (Objects.nonNull(transLog)) {
            transLogService.insertSelective(transLog);
        }
    }


    private Integer getRepayTotal(List<RepayDetailLogWithBLOBs> repayDetailLogList) {
        return repayDetailLogList.stream().mapToInt(RepayDetailLogWithBLOBs::getRealRepayAmount).sum();
    }

}
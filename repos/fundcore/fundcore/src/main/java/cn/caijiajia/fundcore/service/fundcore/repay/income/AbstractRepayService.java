package cn.caijiajia.fundcore.service.fundcore.repay.income;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.AibankdcpOperatorDataBaseService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.UuidUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
public abstract class AbstractRepayService {

    @Autowired
    protected StagePlanService stagePlanService;

    @Autowired
    protected StageOrderService stageOrderService;

    @Autowired
    protected TransLogService transLogService;

    @Autowired
    protected BizFlowFactory bizFlowFactory;

    @Autowired
    private RepayConfigs repayConfigs;

    @Autowired
    private BankBizDecisionService bankBizDecisionService;

    @Autowired
    private AibankdcpOperatorDataBaseService operatorDataBaseService;

    protected static final String INCOME_NOTIFY_TEMPLATE = "%s.REPAY.INCOME.NOTIFY";



    public void updateStagePlanHbPayOff(String stageOrderNo, int stageNo, Date hbRepaiedTime, boolean updateStageOrder) {
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo(stageOrderNo);
        stagePlan.setStageNo(stageNo);
        stagePlan.setHbStatus(StageOrderStatus.PAY_OFF.name());
        stagePlan.setHbRepaidTime(hbRepaiedTime);
        stagePlanService.updatePlanByOrderNoAndStageNo(stagePlan, stageOrderNo, stageNo);
        if (updateStageOrder) {
            StageOrder order = this.stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            if (order.getTotalStage().equals(stageNo)) {
                updateStageOrderHbPayOff(order, hbRepaiedTime);
            }
        }
    }

    public void updateStageOrderHbPayOff(StageOrder stageOrder, Date settleUpAt) {
        StageOrder req = new StageOrder();
        req.setId(stageOrder.getId());
        req.setHbStatus(StageOrderStatus.PAY_OFF.name());
        req.setSettleUpAt(settleUpAt);
        this.stageOrderService.updateByPrimaryKeySelective(req);
    }

    public TransLog buildTransLog(@NotNull IncomeNotify incomeNotify, String transType, int beginStage, int endStage, String result, Date merchDate) {
        String accountingStage = incomeNotify.getAccountingStage();
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UuidUtils.getUuid());
        transLog.setTransType(transType);
        transLog.setSubTransType(transType);
        transLog.setBatchNo(incomeNotify.getBizSerial().substring(0, incomeNotify.getBizSerial().lastIndexOf("-")));
        transLog.setStageOrderNo(incomeNotify.getStageOrderNo());
        transLog.setBeginStage(beginStage);
        transLog.setEndStage(endStage);
        transLog.setResult(result);
        transLog.setUid(incomeNotify.getUid());
        transLog.setAmount(incomeNotify.getBankAmount());
        transLog.setReconState(ReconResultStatus.UNRECON.toString());
        transLog.setBank(incomeNotify.getBank());
        transLog.setDeductChannel(incomeNotify.getDeductChannel());
        transLog.setMerchDate(merchDate);
        transLog.setRespInfo(JSONObject.toJSONString(incomeNotify));
        //记录扩展字段，退货逻辑使用
        transLog.setRsv1(incomeNotify.getExt());
        transLog.setBizSerial(incomeNotify.getBizSerial());
        // 核心入账前 调资方才需要 拼接
        if (operatorDataBaseService.isDCPGrayScale(incomeNotify.getBank(),JSON.parseObject(incomeNotify.getExt()))
                && "BEFORE_LOAN".equals(accountingStage)){
            transLog.setBizSerial(incomeNotify.getBizSerial() + "-" + incomeNotify.getStageOrderNo());
            transLog.setParentSerial(incomeNotify.getBizSerial());
        }
        return transLog;

    }

    /**
     * 启动业务流
     *
     * @param bank
     * @param stagePlans
     * @param stageOrder
     * @param bizSerial
     * @param isSettle
     * @param dataJson
     */
    public void createRepayBizFlowTask(String bank, List<StagePlan> stagePlans, StageOrder stageOrder, String bizSerial, boolean isSettle, JSONObject dataJson) {
        String bankFormat = String.format(INCOME_NOTIFY_TEMPLATE, bank);
        String bsKey = repayConfigs.getRepayBizkey().getOrDefault(bankFormat, repayConfigs.getRepayBizkey().get(bank));
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(bank);
        // 还款上下文
        dataJson = null == dataJson ? new JSONObject() : dataJson;
        dataJson.put("isIncomeNotify", true);
        RepayTransBo bo = RepayTransBo.builder().bizSupport(BizSupportEnum.REPAY)
                .bizSerial(bizSerial).bank(bank)
                .repayReq(RepayReq.builder().orderNo(stageOrder.getStageOrderNo()).uid(stageOrder.getUid())
                        .stagePlans(buildRepayStagePlan(stagePlans)).bizSerial(bizSerial).cardNo(stageOrder.getLendCardNo()).build())
                .dataJson(dataJson)
                .stageNoList(stagePlans.stream().map(StagePlan::getStageNo).collect(Collectors.toList()))
                .loanNo(stageOrder.getLoanReceiptNo())
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .settle(isSettle)
                .repayDate(new Date())
                .amount(stagePlans.stream().mapToInt(StagePlan::getTotalAmount).sum())
                .resultMap(null)
                .bank(bank)
                .transType(TransType.INCOME.name())
                .assetId(stageOrder.getAssetId())
                .collaborativeEntity(stageOrder.getCollaborativeEntity())
                .build();
        log.info("创建同步还款业务流{}", JSONObject.toJSONString(bo));
        bizFlowFactory.runBizFlow(bank, bsKey, bizSerial, facts, bo);
    }

    public boolean checkIsProcessing(StagePlan stageplan) {
        TransLogExample example = new TransLogExample();
        TransLogExample.Criteria criteria = example.createCriteria().andStageOrderNoEqualTo(stageplan.getStageOrderNo())
                .andTransTypeIn(Arrays.asList(TransType.REPAY.name(),TransType.INCOME.name()))
                .andResultEqualTo(StatusEnum.UNKNOWN.name());
        if (transLogService.getCommonSwitch()) {
            criteria.andBankEqualTo(stageplan.getFund());
        }
        List<TransLog> transLogs = this.transLogService.selectTransLogs(example);
        if (CollectionUtils.isNotEmpty(transLogs)) {
            return transLogs.stream().anyMatch(x -> stageplan.getStageNo() >= x.getBeginStage() && stageplan.getStageNo() <= x.getEndStage());
        }
        return false;
    }

    private List<RepayReq.StagePlanBo> buildRepayStagePlan(List<StagePlan> stagePlans) {
        List<RepayReq.StagePlanBo> result = new ArrayList<>();
        stagePlans.stream().forEach(x -> {
            RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder()
                    .stageOrderNo(x.getStageOrderNo())
                    .totalStage(x.getTotalStage())
                    .stage(x.getStageNo())
                    .build();
            result.add(stagePlanBo);
        });
        return result;
    }

}

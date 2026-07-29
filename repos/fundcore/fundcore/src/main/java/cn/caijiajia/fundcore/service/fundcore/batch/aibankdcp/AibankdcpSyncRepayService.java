package cn.caijiajia.fundcore.service.fundcore.batch.aibankdcp;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.CommonSyncRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@SupportBank(value = BankEnum.AIBANKDCP)
public class AibankdcpSyncRepayService extends CommonSyncRepayService {


    @Autowired
    private TransLogService transLogService;

    @Autowired
    private RepayConfigs repayConfigs;

    @Autowired
    private BankBizDecisionService bankBizDecisionService;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    protected StagePlanMapper stagePlanMapper;

    @Override
    public Integer getCount(Date date) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andRepayDateEqualTo(date).andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanMapper.countByExample(stagePlanExample);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {

        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andRepayDateEqualTo(date)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        stagePlanExample.setOrderByClause("id asc limit " + begin + "," + limit);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        if (CollectionUtils.isNotEmpty(stagePlans)){
            stagePlans.forEach(stagePlan -> {
                if (!checkIsProcessing(stagePlan) && !recheckFundStatusPayOff(stagePlan))  {
                    log.info("开始执行推送还款信息,{}", JSON.toJSONString(stagePlan));
                    handleTask(stagePlan);
                }else{
                    log.info("已经创建还款流水不再推送,{}",JSON.toJSONString(stagePlan));
                }
            });
        }

    }

    private void handleTask(StagePlan stagePlan) {

        StageOrder stageOrder = this.stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());

        //创建translog,建业务流
        createRepayBizFlowTask(BankEnum.AIBANKDCP.name(), Arrays.asList(stagePlan),stageOrder,addTransLog(stagePlan,stageOrder),false,null);
    }

    public void createRepayBizFlowTask(String bank, List<StagePlan> stagePlans, StageOrder stageOrder, String bizSerial, boolean isSettle, JSONObject dataJson) {
        String bsKey = repayConfigs.getRepayBizkey().get(bank);
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(bank);
        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder()
                .bizSerial(bizSerial).bank(bank)
                .repayReq(RepayReq.builder().orderNo(stageOrder.getStageOrderNo()).uid(stageOrder.getUid())
                        .stagePlans(buildRepayStagePlan(stagePlans)).bizSerial(bizSerial).cardNo(stageOrder.getLendCardNo()).build())
                .dataJson(null == dataJson ? new JSONObject() : dataJson)
                .stageNoList(stagePlans.stream().map(StagePlan::getStageNo).collect(Collectors.toList()))
                .loanNo(stageOrder.getLoanReceiptNo())
                .uid(stageOrder.getUid())
                .orderNo(stageOrder.getStageOrderNo())
                .settle(isSettle)
                .repayDate(new Date())
                .amount(stagePlans.stream().mapToInt(StagePlan::getTotalAmount).sum())
                .resultMap(null)
                .bank(bank)
                .assetId(stageOrder.getAssetId())
                .build();
        bizFlowFactory.runBizFlow(bank, bsKey, bizSerial, facts, bo);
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

    public String addTransLog(StagePlan stagePlan,StageOrder stageOrder) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UuidUtils.getUuid());
        transLog.setBizSerial(UuidUtils.getUuid());
        transLog.setTransType(TransType.INCOME.name());
        transLog.setStageOrderNo(stagePlan.getStageOrderNo());
        transLog.setBeginStage(stagePlan.getStageNo());
        transLog.setEndStage(stagePlan.getStageNo());
        transLog.setResult(StatusEnum.UNKNOWN.name());
        transLog.setUid(stageOrder.getUid());
        transLog.setAmount(stagePlan.getTotalAmount());
        transLog.setReconState(ReconResultStatus.UNRECON.toString());
        transLog.setBank(stageOrder.getFund());
        this.transLogService.insertTransLog(transLog);
        return transLog.getBizSerial();
    }

    public String addTransLog(List<StagePlan> stagePlans,StageOrder stageOrder) {
        IntSummaryStatistics stageNoStatistics = stagePlans.stream().collect(Collectors.summarizingInt(StagePlan::getStageNo));
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UuidUtils.getUuid());
        transLog.setBizSerial(UuidUtils.getUuid());
        transLog.setTransType(TransType.REPAY.name());
        transLog.setSubTransType(TransType.REPAY.name());
        transLog.setStageOrderNo(stageOrder.getStageOrderNo());
        transLog.setBeginStage(stageNoStatistics.getMin());
        transLog.setEndStage(stageNoStatistics.getMax());
        transLog.setResult(StatusEnum.UNKNOWN.name());
        transLog.setUid(stageOrder.getUid());
        transLog.setAmount(stagePlans.stream().mapToInt(StagePlan::getTotalAmount).sum());
        transLog.setReconState(ReconResultStatus.UNRECON.toString());
        transLog.setBank(stageOrder.getFund());
        transLog.setAssetId(stageOrder.getAssetId());
        this.transLogService.insertTransLog(transLog);
        return transLog.getBizSerial();
    }


    private boolean checkIsProcessing(StagePlan stageplan) {
        TransLogExample example = new TransLogExample();
        TransLogExample.Criteria criteria = example.createCriteria().andStageOrderNoEqualTo(stageplan.getStageOrderNo())
                .andTransTypeIn(Arrays.asList(TransType.REPAY.name(),TransType.INCOME.name()))
                .andResultEqualTo(StatusEnum.UNKNOWN.name());
        if (transLogService.getCommonSwitch()) {
            criteria.andBankEqualTo(stageplan.getFund());
        }
        List<TransLog> transLogs = this.transLogService.selectTransLogs(example);
        if (CollectionUtils.isNotEmpty(transLogs)) {
            boolean flag = transLogs.stream().anyMatch(x -> stageplan.getStageNo() >= x.getBeginStage() && stageplan.getStageNo() <= x.getEndStage());
            return flag;
        }
        return false;
    }

    private boolean recheckFundStatusPayOff(StagePlan stagePlan) {
        boolean payOff = this.stagePlanService.isStagePlanFundPayOff(stagePlan.getStageOrderNo(), Arrays.asList(stagePlan.getStageNo()));
        if (payOff) {
            log.info("该笔分期已对资结清，{}", JSONObject.toJSONString(stagePlan));
        }
        return payOff;
    }
}

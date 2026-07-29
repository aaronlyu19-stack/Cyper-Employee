package cn.caijiajia.fundcore.job.file.msfund;

import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.IRepayDetailResolveService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.REPAY_SYMBOL_SPEC;
import static java.util.stream.Collectors.groupingBy;

@Slf4j
@Service
@SupportBank(value = BankEnum.MSFUND)
public class MsFundRepayDetialSerice implements IRepayDetailResolveService {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private CommonOrderQueryService commonOrderQueryService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private CommonRepayTrialService commonRepayTrialService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private Configs configs;

    private static final String MSFUND_ASSET_ID = "MSFUND_ZSPH";


    @Override
    public List<String> getStagePlans(Date execDt) {
        execDt = new DateTime(execDt).withTimeAtStartOfDay().toDate();
        List<String> resultList = new ArrayList<>();
        //todo bobank-repay-bugfix-1
        int gracePeriod = Optional.ofNullable(fundConfigService.getGracePeriod(BankEnum.MSFUND.toString(), MSFUND_ASSET_ID))
                .orElse(0);
        Date startDate = new DateTime(execDt).withTimeAtStartOfDay().minusDays(gracePeriod).toDate();
        //获取数禾还款成功的数据
        StagePlanExample exampleRepayDetail1 = new StagePlanExample();
        exampleRepayDetail1.createCriteria()
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andFundPreStatusIsNull()
                .andHbRepaidTimeBetween(execDt, new DateTime(execDt).plusDays(1).toDate())
                .andRepayDateGreaterThanOrEqualTo(startDate)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        log.info("MsFundRepayDetialSerice_execDt:{},{}",execDt,JSONObject.toJSONString(exampleRepayDetail1));
        List<StagePlan> stagePlansRepayDetail1 = stagePlanService.getStagePlanByExample(exampleRepayDetail1);

        //获取数禾还款成功的数据
        StagePlanExample exampleRepayDetail2 = new StagePlanExample();
        exampleRepayDetail2.createCriteria()
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andFundPreStatusIsNull()
                .andRepayDateEqualTo(execDt)
                .andHbRepaidTimeLessThan(execDt)
                .andRepayDateGreaterThanOrEqualTo(startDate)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlansRepayDetail2 = stagePlanService.getStagePlanByExample(exampleRepayDetail2);

        /**
          本金利息结清就推送资方,这是hbstatus非PAY_OFF, 所以推还款文件需要抓取出这部分数据,
          由于sparking配置了PRINCIPAL_INTEREST_PAY_OFF_PUSH_FUND,所以stagePlan表的
          hb_pre_status会打上PRINCIPAL_INTEREST_ADVANCE 标记,通过该标记可筛选出
         */
        StagePlanExample exampleRepayDetail3 = new StagePlanExample();
        exampleRepayDetail3.createCriteria()
                .andHbStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andHbRepaidTimeBetween(execDt, new DateTime(execDt).plusDays(2).toDate()) //扩一天防止丢失部分还款更新了时间的数据
                .andHbPreStatusEqualTo(RepayCheckEnum.PRINCIPAL_INTEREST_ADVANCE.toString())
                .andRepayDateGreaterThanOrEqualTo(startDate)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlansRepayDetail3 = stagePlanService.getStagePlanByExample(exampleRepayDetail3);


        List<StagePlan> stagePlansRepayDetail = new ArrayList<>();
        stagePlansRepayDetail.addAll(stagePlansRepayDetail1);
        stagePlansRepayDetail.addAll(stagePlansRepayDetail2);
        stagePlansRepayDetail.addAll(stagePlansRepayDetail3);
        log.info("MsFundRepayDetialSerice_stagePlansRepayDetail:{},{}",execDt,JSONObject.toJSONString(stagePlansRepayDetail));
        resultList.addAll(getPlanList(stagePlansRepayDetail,execDt));
        return resultList;
    }

    private List<String> getPlanList(List<StagePlan> stagePlansRepayDetail,Date execDt) {
        List<String> resultList = new ArrayList<>();
        if(CollectionUtils.isEmpty(stagePlansRepayDetail)){
            log.info("MsFundRepayDetialSerice_execDt_no_repay_detail:{}",execDt);
            return resultList;
        }
        Map<String, List<StagePlan>> orderMap = stagePlansRepayDetail.stream().collect(groupingBy(StagePlan::getStageOrderNo));
        orderMap.entrySet().stream().map(entry->{
            //提前结清\正常\逾期
            String orderNo = entry.getKey();
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            //还款计划
//            RepayPlanStoreResult repayPlanStoreResult = commonOrderQueryService.getRepayPlanStoreResult(stageOrder);

            List<StagePlan> stagePlanList = entry.getValue().stream().sorted(Comparator.comparing(StagePlan::getStageNo)).collect(Collectors.toList());
            if(stagePlanList.size() > 1){
                if(stagePlanList.get(0).getTotalStage() == stagePlanList.stream().max((o1,o2)->o1.getStageNo()-o2.getStageNo()).get().getStageNo()){
                    //拆分逾期部分 逐期调用还款计划接口获取本息罚
//                    List<StagePlan> stagePlansOverDue = stagePlanList.stream().filter(stagePlan -> stagePlan.getRepayDate().before(execDt)).collect(Collectors.toList());
//                    if(CollectionUtils.isNotEmpty(stagePlansOverDue)){
//                        stagePlansOverDue.stream().filter(stagePlan -> stagePlan.getRepayDate().before(execDt)).forEach(o->resultList.addAll(getFundStagePlans(o,stageOrder,repayPlanStoreResult)));
//                    }
                    //提前结清部分 调用还款试算接口获取本息
//                    List<StagePlan> stagePlansAdvanceDue = stagePlanList.stream().filter(stagePlan -> !stagePlan.getRepayDate().before(execDt)).collect(Collectors.toList());
//                    if(CollectionUtils.isNotEmpty(stagePlansAdvanceDue)){
                        resultList.addAll(getFundRepayTrial(stageOrder,execDt));
//                    }
                }else{
                    //逐期调用还款计划获取本息罚
                    stagePlanList.stream().forEach(o->resultList.addAll(getFundStagePlans(o,stageOrder,null)));
                }
            }else{
                //最后一期提前结清 调用还款试算接口获取本息
                if(stagePlanList.get(0).getTotalStage() == stagePlanList.get(0).getStageNo()
                        && stagePlanList.get(0).getRepayDate().after(execDt)){
                    resultList.addAll(getFundRepayTrial(stageOrder,execDt));
                //单期正常还款 调用还款计划接口获取本息罚
                }else{
                    if(stagePlanList.get(0).getRepayDate().after(execDt)){
                        log.info("MsFundRepayDetialSerice_execDt_hold账,{}",JSONObject.toJSONString(stagePlanList.get(0)));
                    }else{
                        resultList.addAll(getFundStagePlans(stagePlanList.get(0),stageOrder,null));
                    }
                }
            }
            return true;
        }).collect(Collectors.toList());
        return resultList;
    }

    // 调资方还款计划接口
    private List<String> getFundStagePlans(StagePlan stagePlan,StageOrder stageOrder,RepayPlanStoreResult repayPlanStoreResult){
        List<RepayDetailLogWithBLOBs> queryRepayDetailsWithBLOBS = repayDetailLogService.queryRepayDetailsWithBLOBS(stageOrder.getStageOrderNo(), Lists.newArrayList(stagePlan.getStageNo()));
        List<RepayDetailLogWithBLOBs>  repayDetailLogLsit = null;
        if(CollectionUtils.isNotEmpty(queryRepayDetailsWithBLOBS)) {
            log.info("MsFundRepayDetialSerice_repayDetailLogLsit_1,{}",JSONObject.toJSONString(repayDetailLogLsit));
            repayDetailLogLsit = queryRepayDetailsWithBLOBS.stream().filter(repayDetailLog -> repayDetailLog.getRsvTxt2() != null).collect(Collectors.toList());
        }
        if(CollectionUtils.isNotEmpty(repayDetailLogLsit)){
            RepayDetailLogWithBLOBs repayDetailLog =repayDetailLogLsit.get(0);
            repayPlanStoreResult = JSONObject.parseObject(repayDetailLog.getRsvTxt2(),RepayPlanStoreResult.class);
            log.info("MsFundRepayDetialSerice_getFundStagePlans_1,{}",JSONObject.toJSONString(repayPlanStoreResult));
        }else{
            repayPlanStoreResult = commonOrderQueryService.getRepayPlanStoreResult(stageOrder);
            log.info("MsFundRepayDetialSerice_getFundStagePlans_2,{}",JSONObject.toJSONString(repayPlanStoreResult));
        }
        if(null != repayPlanStoreResult){
            List<String> resultList = new ArrayList<>();
            List<RepayPlanStoreResult.RepayPlan> repayPlans = repayPlanStoreResult.getPlans();
            RepayPlanStoreResult.RepayPlan repayPlan = repayPlans.stream().filter(o->o.getStageNo() == stagePlan.getStageNo()).collect(Collectors.toList()).get(0);
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                    .assetId(stageOrder.getAssetId()).build());
            resultList.add(new StringBuilder()
                    .append(creditInfo.getCreditNo())
                    .append(REPAY_SYMBOL_SPEC)
                    .append(stagePlan.getStagePlanNo())
                    .append(REPAY_SYMBOL_SPEC)
                    .append("")
                    .append(REPAY_SYMBOL_SPEC)
                    .append(stageOrder.getLoanReceiptNo())
                    .append(REPAY_SYMBOL_SPEC)
                    .append(stagePlan.getStageNo())
                    .append(REPAY_SYMBOL_SPEC)
                    .append(MoneyUtil.fen2Yuan(repayPlan.getOweComponents().stream().filter(o->o.getType().equals("PRINCIPAL")).findFirst().orElse(new BankStagePlanBo.BalanceItem()).getAmount()))
                    .append(REPAY_SYMBOL_SPEC)
                    .append(MoneyUtil.fen2Yuan(repayPlan.getRemainAmount()))
                    .append(REPAY_SYMBOL_SPEC)
                    .append(MoneyUtil.fen2Yuan(repayPlan.getOweComponents().stream().filter(o->o.getType().equals("FEE")).findFirst().orElse(new BankStagePlanBo.BalanceItem()).getAmount()))
                    .append(REPAY_SYMBOL_SPEC)
                    .append("05")
                    .append(REPAY_SYMBOL_SPEC)
                    .append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD))
                    .append(REPAY_SYMBOL_SPEC)
                    .append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.HH_MM_SS))
                    .append(REPAY_SYMBOL_SPEC)
                    .append(getRecieveAcct(stageOrder,stagePlan.getStageNo()))
                    .append(REPAY_SYMBOL_SPEC)
                    .append(MoneyUtil.fen2Yuan(repayPlan.getOweComponents().stream().filter(o->o.getType().equals("INTEREST")).findFirst().orElse(new BankStagePlanBo.BalanceItem()).getAmount()))
                    .toString());
            return resultList;
        }
        return null;
    }
    // 调资方还款试算接口
    private List<String> getFundRepayTrial(StageOrder stageOrder,Date execDt){
        List<String> resultList = new ArrayList<>();
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
        StagePlan stagePlan = stagePlans.stream().max((o1, o2) -> o1.getStageNo()-o2.getStageNo()).get();
        Date trailDate = stagePlan.getHbRepaidTime() !=null ? stagePlan.getHbRepaidTime() : execDt;
        RepayTrialResp repayTrialResp = null ;
        List<RepayDetailLogWithBLOBs> queryRepayDetailsWithBLOBS = repayDetailLogService.queryRepayDetailsWithBLOBS(stageOrder.getStageOrderNo(), Lists.newArrayList(stageOrder.getTotalStage()));
        List<RepayDetailLogWithBLOBs>  repayDetailLogLsit = null;
        if(CollectionUtils.isNotEmpty(queryRepayDetailsWithBLOBS)) {
            log.info("MsFundRepayDetialSerice_repayDetailLogLsit,{}",JSONObject.toJSONString(queryRepayDetailsWithBLOBS));
            repayDetailLogLsit = queryRepayDetailsWithBLOBS.stream().filter(repayDetailLog -> repayDetailLog.getRsvTxt2() != null).collect(Collectors.toList());
        }
        if(CollectionUtils.isNotEmpty(repayDetailLogLsit)){
            RepayDetailLogWithBLOBs repayDetailLog = repayDetailLogLsit.get(0);
            repayTrialResp = JSONObject.parseObject(repayDetailLog.getRsvTxt2(),RepayTrialResp.class);
            log.info("MsFundRepayDetialSerice_getFundRepayTrial_1,{}",JSONObject.toJSONString(repayTrialResp));
        }else{
            repayTrialResp = getRepayTrialInfo(stageOrder.getStageOrderNo(),trailDate);
            log.info("MsFundRepayDetialSerice_getFundRepayTrial_2,{}",JSONObject.toJSONString(repayTrialResp));
        }
        if(null != repayTrialResp){
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                    .assetId(stageOrder.getAssetId()).build());
            resultList.add(new StringBuilder()
                    .append(creditInfo.getCreditNo())
                    .append(REPAY_SYMBOL_SPEC)
                    .append(stageOrder.getTransSerial())
                    .append(REPAY_SYMBOL_SPEC)
                    .append("")
                    .append(REPAY_SYMBOL_SPEC)
                    .append(stageOrder.getLoanReceiptNo())
                    .append(REPAY_SYMBOL_SPEC)
                    .append("")
                    .append(REPAY_SYMBOL_SPEC)
                    .append(MoneyUtil.fen2Yuan(repayTrialResp.getPrincipal().intValue()))
                    .append(REPAY_SYMBOL_SPEC)
                    .append(MoneyUtil.fen2Yuan(repayTrialResp.getTotalAmt().intValue()))
                    .append(REPAY_SYMBOL_SPEC)
                    .append(MoneyUtil.fen2Yuan(repayTrialResp.getInterest().intValue()))
                    .append(REPAY_SYMBOL_SPEC)
                    .append("04")
                    .append(REPAY_SYMBOL_SPEC)
                    .append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD))
                    .append(REPAY_SYMBOL_SPEC)
                    .append(DateUtils.dateToString(stagePlan.getHbRepaidTime(), DateStyle.HH_MM_SS))
                    .append(REPAY_SYMBOL_SPEC)
                    .append(getRecieveAcct(stageOrder,stageOrder.getTotalStage()))
                    .append(REPAY_SYMBOL_SPEC)
                    .append(MoneyUtil.fen2Yuan(repayTrialResp.getPenaltyInterest() != null ? repayTrialResp.getPenaltyInterest().intValue() : 0))
                    .toString());
            return resultList;
        }
        return null;
    }

    /**
     * 收单账户
     * @param stageOrder
     * @param stageNo
     * @return
     */
    public String getRecieveAcct(StageOrder stageOrder,Integer stageNo){
        Map<String, Object> map = configs.getBankProperties().get(stageOrder.getFund());
        String recieveAcct = "";
        List<TransLog> transLogs = transLogService.listTransLogByStageRange(stageOrder.getStageOrderNo(),stageOrder.getFund(),stageNo);
        if(CollectionUtils.isNotEmpty(transLogs)){
            recieveAcct = RepayTypeEnum.ONLINE.name().equals(transLogs.get(0).getSubTransType()) ? map.getOrDefault("OnlineRecieveAcct","").toString() : map.getOrDefault("OfflineRecieveAcct","").toString();
        }
        return recieveAcct;
    }
    /**
     * 获取试算成分明细
     * @param stageOrderNo
     * @return
     */
    public RepayTrialResp getRepayTrialInfo(String stageOrderNo,Date trailDate) {
        Map<String, Integer> resultMap = new HashMap<>();
        resultMap.put(RepayCheckEnum.SETTLE_ADVANCE.toString(), 1);
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(stageOrderNo);
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .loanNo(stageOrder.getLoanReceiptNo())
                .orderNo(stageOrderNo)
                .resultMap(resultMap)
                .uid(stageOrder.getUid())
                .repayDate(trailDate)
                .build();
        JSONObject obtainData = obtainDataService.obtainDate(repayTransBo.getBank(), ObtainTypeEnum.REPAY_TRAIL, repayTransBo);
        if (repayTransBo.getDataJson() != null) {
            repayTransBo.getDataJson().putAll(obtainData);
        } else {
            repayTransBo.setDataJson(obtainData);
        }
        log.info("资金方还款试算入参bank=[{}],repayTransBo=[{}]", stageOrder.getFund(), repayTransBo);
        RepayTrialResp repayTrialResp = commonRepayTrialService.repayTrialV2(repayTransBo);
        log.info("资金方还款试算结果bank=[{}],repayTrialResp=[{}]", stageOrder.getFund(), JSON.toJSONString(repayTrialResp));
        return  repayTrialResp;
    }
}

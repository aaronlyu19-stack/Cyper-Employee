package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.bqdbank;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.LoanIncomeInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.IRepayFileResolveService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 青岛银行新系统组装还款文件内容
 *
 * @author wangyue
 */
@Slf4j
@Service("bqdBankRepayFileResolveService")
@SupportBank(BankEnum.BQDBANK)
public class BqdBankRepayFileResolveServiceImpl implements IRepayFileResolveService {

    private static final String SPLIT_SYMBOL_1 = "|";

    private static final String SPLIT_SYMBOL_2 = "||";

    /**
     * 处理类型   01--Bank  02--Partner
     */
    private static final String PRO_TYPE_BANK = "01";

    /**
     * 按照资方文档  0-期供还款  2-提前结清
     */
    private static final String NORMAL_REPAY = "0";
    private static final String SETTLE_REPAY = "2";

    /**
     * 还款账户类型：00-银行卡，99-兜底线下
     */
    private static final String RPYACCTTYPE_ONLINE = "00";
    private static final String RPYACCTTYPE_OFFLINE = "99";


    @Resource
    private StageOrderMapper stageOrderMapper;

    @Resource
    private Configs configs;

    @Resource
    private StagePlanMapper stagePlanMapper;

    @Resource
    private TransLogService transLogService;

    @Resource
    private StageOrderService stageOrderService;

    @Resource
    private ObtainCardService obtainCardService;

    @Resource
    private LoanIncomeInfoService loanIncomeInfoService;

    /**
     * 入参execDt为job执行时的时间，这样会把当天的部分还款也计算到还款文件中给到资方
     * 目前需求只提供昨日的还款数据，取当天零点时间即可
     * @param execDt
     * @return
     */
    @Override
    public List<StagePlan> getRepayPlans(Date execDt) {
        execDt = DateUtils.getStartTimeOfDay(execDt);
        log.info("BqdBankRepayFileResolveServiceImpl#getRepayPlans的输入参数execDt=[{}]", DateUtils.dateToString(execDt, DateStyle.YYYY_MM_DD_HH_MM_SS));
        List<StagePlan> normalRepayPlanList = getNormalRepayPlan(execDt);
        buildRepayPlanContent(normalRepayPlanList, execDt);
        List<StagePlan> earlySettleRepayPlanList = getEarlySettleRepayPlan(execDt);
        buildRepayPlanContent(earlySettleRepayPlanList, execDt);

        List<StagePlan> repayPlans = new ArrayList<>(normalRepayPlanList);
        repayPlans.addAll(earlySettleRepayPlanList);
        return repayPlans;
    }


    /**
     * 获取正常到期还款的还款计划数据，包括提前还款(hold到还款日)，不包括已经代偿的还款计划
     */
    private List<StagePlan> getNormalRepayPlan(Date execDate) {
        log.info("BqdBankRepayFileResolveServiceImpl#getNormalRepayPlan的输入参数execDt=[{}]", DateUtils.dateToString(execDate, DateStyle.YYYY_MM_DD_HH_MM_SS));
        Integer repayGracePeriod = configs.getFundcoreRepayGracePeriod().get(DbKeyThreadlocalStore.getBankThreadLocal());
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                //到期或宽限期内的还款计划
                .andRepayDateBetween(new DateTime(execDate).minusDays(repayGracePeriod).toDate(), DateUtils.addDay(execDate,1))
                //还呗还款时间早于执行job的开始时间(包含跨日的特殊情况)
                .andHbRepaidTimeLessThan(new DateTime(execDate).plusDays(1).toDate())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        List<StagePlan> toRemove = Lists.newArrayList();
        if(CollectionUtils.isNotEmpty(stagePlans)){
            stagePlans.forEach(plan->{
                StageOrder order = stageOrderService.getStageOrderByStageOrderNo(plan.getStageOrderNo());
                if (Objects.equals(StagePlanStatusEnum.PAY_OFF.name(),order.getHbStatus()) && !plan.getStageNo().equals(order.getTotalStage())){
                    toRemove.add(plan);
                }
                //过滤掉还款日前一天提前结清的数据
                if(plan.getStageNo() == plan.getTotalStage() && DateUtils.compareDate(plan.getHbRepaidTime(),plan.getRepayDate()) < 0){
                    toRemove.add(plan);
                }
                //特殊处理：最后一期还款，标记成结清传给资方
                if (plan.getStageNo().equals(plan.getTotalStage())) {
                    //按照资方文档  0-期供还款  2-提前结清
                    plan.setIsSettleUpStart("2");
                } else {
                    //按照资方文档  0-期供还款  2-提前结清
                    plan.setIsSettleUpStart("0");
                }
            });
        }
        stagePlans.removeAll(toRemove);
        log.info("BqdBankRepayFileResolveServiceImpl#getNormalRepayPlan的输出参数repayPlans=[{}]", JSON.toJSONString(stagePlans));
        return new ArrayList<>(stagePlans);
    }

    /**
     * 获取提前结清还款的还款计划数据
     */
    private List<StagePlan> getEarlySettleRepayPlan(Date execDate) {
        log.info("BqdBankRepayFileResolveServiceImpl#getEarlySettleRepayPlan的输入参数execDt=[{}]", DateUtils.dateToString(execDate, DateStyle.YYYY_MM_DD_HH_MM_SS));
        List<StagePlan> earlySettleRepayPlanList = new ArrayList<>();
        StageOrderExample example = new StageOrderExample();
        example.createCriteria()
                .andHbStatusEqualTo(StageOrderStatus.PAY_OFF.name())
                .andFundStatusEqualTo(StageOrderStatus.LENDING.name())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StageOrder> stageOrderList = stageOrderMapper.selectByExample(example);
        log.info("BqdBankRepayFileResolveServiceImpl#stageOrderList=[{}]", JSON.toJSONString(stageOrderList));

        if (CollectionUtils.isNotEmpty(stageOrderList)) {
            //遍历查找提前结清的还款计划
            for (StageOrder stageOrder : stageOrderList) {
                StagePlanExample stagePlanExample = new StagePlanExample();
                stagePlanExample.createCriteria()
                        .andStageOrderNoEqualTo(stageOrder.getStageOrderNo())
                        .andStageNoEqualTo(stageOrder.getTotalStage())
                        .andRepayDateGreaterThan(execDate)
                        .andHbRepaidTimeLessThan(new DateTime(execDate).plusDays(1).withTimeAtStartOfDay().toDate())
                        .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
                List<StagePlan> stagePlanList = stagePlanMapper.selectByExample(stagePlanExample);
                log.info("getEarlySettleRepayPlan#stagePlanList=[{}]", JSON.toJSONString(stagePlanList));
                if (CollectionUtils.isNotEmpty(stagePlanList)) {
                    StagePlan maxStagePlan = stagePlanList.stream().max(Comparator.comparing(StagePlan::getStageNo)).get();
                    String hbRepaidTime = DateUtils.dateToString(maxStagePlan.getHbRepaidTime(), DateStyle.YYYY_MM_DD);
                    String execDateStr = DateUtils.dateToString(execDate, DateStyle.YYYY_MM_DD);
                    log.info("getEarlySettleRepayPlan#maxStagePlan=[{}] hbRepaidTime=[{}] execDateStr=[{}]", JSON.toJSONString(maxStagePlan), hbRepaidTime, execDateStr);
                    if(StringUtils.equals(hbRepaidTime, execDateStr)){
                        earlySettleRepayPlanList.add(maxStagePlan);
                    }
                }
            }
        }
        if(CollectionUtils.isNotEmpty(earlySettleRepayPlanList)){
            earlySettleRepayPlanList.forEach(plan->{
                //按照资方文档  0-期供还款  2-提前结清
                plan.setIsSettleUpStart("2");
            });
        }
        log.info("BqdBankRepayFileResolveServiceImpl#getEarlySettleRepayPlan的输出参数repayPlans=[{}]", JSON.toJSONString(earlySettleRepayPlanList));
        return earlySettleRepayPlanList;
    }

    /**
     * 构建还款计划
     */
    private void buildRepayPlanContent(List<StagePlan> repayPlans, Date execDt) {
        String transSerial;
        StringBuilder finalResult;
        String loanReceiptNo;
        if (CollectionUtils.isNotEmpty(repayPlans)) {
            for (StagePlan stagePlan : repayPlans) {
                finalResult = new StringBuilder();
                //扣款交易流水号
                transSerial = UUID.randomUUID().toString();
                loanReceiptNo=stagePlan.getLoanReceiptNo();
                finalResult.append(transSerial).append(SPLIT_SYMBOL_1)
                        //处理类型 固定值01
                        .append(PRO_TYPE_BANK).append(SPLIT_SYMBOL_1)
                        //还款日期
                        .append(DateUtils.dateToString(DateUtils.addDay(execDt, 1), DateStyle.YYYYMMDD)).append(SPLIT_SYMBOL_1)
                        //借据编号
                        .append(loanReceiptNo).append(SPLIT_SYMBOL_2)
                        ////按照资方文档  0-期供还款  2-提前结清
                        .append(stagePlan.getIsSettleUpStart()).append(SPLIT_SYMBOL_2)
                        .append(SPLIT_SYMBOL_1).append(SPLIT_SYMBOL_2);//9-11三个字段的取值先空出来
                buildPaymentInfo(stagePlan.getStageOrderNo(),finalResult,stagePlan.getStageNo());
                // 判断是否已经插入过PROFIT记录，避免重复插入
                String subTransType = SETTLE_REPAY.equals(stagePlan.getIsSettleUpStart()) ? "SETTLE" : "DUE_REPAY";
                boolean profitLogExists = checkProfitLogExists(stagePlan.getStageOrderNo(), stagePlan.getStageNo(), loanReceiptNo, subTransType);
                if (!profitLogExists) {
                    insertProfitLog(SETTLE_REPAY.equals(stagePlan.getIsSettleUpStart()) ? Boolean.TRUE : Boolean.FALSE, transSerial, stagePlan, loanReceiptNo);
                } else {
                    log.info("PROFIT记录已存在，跳过插入。stageOrderNo=[{}] stageNo=[{}] parentSerial=[{}] subTransType=[{}]",
                            stagePlan.getStageOrderNo(), stagePlan.getStageNo(), loanReceiptNo, subTransType);
                }
                log.info("经过buildRepayPlanContent处理后的stagePlan.stageOrderNo=[{}] stagePlan=[{}]", finalResult, JSON.toJSONString(stagePlan));
                stagePlan.setStageOrderNo(finalResult.toString());
            }
        }
    }

    //数禾兜底扣款添加字段
    private void buildPaymentInfo(String stageOrderNo,StringBuilder finalResult,Integer stageNo){
        try {
            //查询[loan_income_info_log]的数据信息
            List<LoanIncomeInfoLog> infoLogList = loanIncomeInfoService.queryIncomeLogsByOrderNoAndStageInAndBizSerialOrderByIdDesc(stageOrderNo,Arrays.asList(stageNo),null);
            //查询【trans_log】表trans_type=INCOME,result=SUCCESS的数据
            TransLogExample transLogExample = new TransLogExample();
            transLogExample.createCriteria().andBizSerialEqualTo(infoLogList.get(0).getBizSeiral())
                    .andResultEqualTo(TransResultStatus.SUCCESS.name())
                    .andTransTypeEqualTo(TransType.INCOME.name());
            List<TransLog> transLogList = transLogService.selectTransLogsWithBlobs(transLogExample);
            if(CollectionUtils.isEmpty(transLogList)){
                TransLogExample transLogExampleList = new TransLogExample();
                transLogExampleList.createCriteria().andBizSerialIn(Lists.transform(infoLogList,LoanIncomeInfoLog::getBizSeiral))
                        .andResultEqualTo(TransResultStatus.SUCCESS.name())
                        .andTransTypeEqualTo(TransType.INCOME.name());
                transLogExampleList.setOrderByClause("id desc");
                transLogList = transLogService.selectTransLogsWithBlobs(transLogExampleList);
            }
            JSONObject respInfo = StringUtils.isNotBlank(transLogList.get(0).getRespInfo()) ? JSONObject.parseObject(transLogList.get(0).getRespInfo()) : null;
            if(!respInfo.isEmpty()){
                JSONObject ext = JSONObject.parseObject(respInfo.getString("ext"));
                Boolean online = (Boolean) ext.getBoolean("online");
                Boolean multiShare = (Boolean) ext.getBoolean("multiShare");
                if(!online || !multiShare){//判断兜底扣线下，12-17不传
                    finalResult.append(SPLIT_SYMBOL_2)
                            .append(SPLIT_SYMBOL_2)
                            .append(SPLIT_SYMBOL_2)
                            .append(SPLIT_SYMBOL_1).append(RPYACCTTYPE_OFFLINE);
                    return;
                }
                //获取卡信息
                CardVo cardVo = obtainCardService.getCardInfo(transLogList.get(0).getCardNo());
                if (Objects.nonNull(cardVo)) {
                    String rpyTradeTime = DateUtils.dateToString(transLogList.get(0).getCreatedAt(), DateStyle.YYYY_MM_DD_HH_MM_SS);//本息回收时间
                    finalResult.append(SPLIT_SYMBOL_1).append(cardVo.getUname()).append(SPLIT_SYMBOL_1)
                            .append(cardVo.getCardNo()).append(SPLIT_SYMBOL_1)
                            .append(cardVo.getBankName()).append(SPLIT_SYMBOL_1)
                            .append(cardVo.getSupernetBankNo()).append(SPLIT_SYMBOL_1)
                            .append(rpyTradeTime).append(SPLIT_SYMBOL_1);
                    if (StringUtils.isNotBlank(ext.getString("settlementSerial"))) {//清算交易编号
                        finalResult.append(ext.getString("settlementSerial")).append(SPLIT_SYMBOL_1);
                    } else if (StringUtils.isNotBlank(respInfo.getString("thidPartSerial"))) {
                        finalResult.append(respInfo.getString("thidPartSerial")).append(SPLIT_SYMBOL_1);
                    } else {
                        finalResult.append(SPLIT_SYMBOL_1);
                    }
                    if (online && multiShare) {//判断为线上
                        finalResult.append(RPYACCTTYPE_ONLINE);
                    }
                } else {
                    throw new CjjServerException(ErrorResponse.NOT_FUND_BIND_CARD_CODE, "卡信息获取异常");
                }
            }
        }catch (Exception e){
            log.warn("BqdBankRepayFileResolveServiceImpl.buildPaymentInfo#stageOrderNo=[{}] stageNo=[{}] e=[{}]",stageOrderNo,stageNo,e);
            throw new CjjServerException(ErrorResponse.UNKNOWN_ERROR_CODE, "数据异常");
        }
    }

    /**
     * 检查是否已经存在相同的 PROFIT 记录
     * @param stageOrderNo 订单号
     * @param endStage 结束期数
     * @param parentSerial 父流水号（借据编号）
     * @param subTransType 子交易类型（SETTLE 或 DUE_REPAY）
     * @return true-已存在，false-不存在
     */
    private boolean checkProfitLogExists(String stageOrderNo, Integer endStage, String parentSerial, String subTransType) {
        TransLogExample example = new TransLogExample();
        example.createCriteria()
                .andStageOrderNoEqualTo(stageOrderNo)
                .andEndStageEqualTo(endStage)
                .andTransTypeEqualTo("PROFIT")
                .andSubTransTypeEqualTo(subTransType)
                .andParentSerialEqualTo(parentSerial);
        List<TransLog> logs = transLogService.selectTransLogs(example);
        boolean exists = CollectionUtils.isNotEmpty(logs);
        if (exists) {
            log.info("checkProfitLogExists#找到已存在的PROFIT记录，数量=[{}] stageOrderNo=[{}] endStage=[{}] parentSerial=[{}] subTransType=[{}]",
                    logs.size(), stageOrderNo, endStage, parentSerial, subTransType);
        }
        return exists;
    }

    private void insertProfitLog(boolean isSettle, String transSerial, StagePlan stagePlan, String loanReceiptNo) {
        log.info("BqdBankRepayFileResolveServiceImpl#insertProfitLog#isSettle=[{}] transSerial=[{}] loanReceiptNo=[{}] stagePlan=[{}]",
                isSettle, transSerial, loanReceiptNo, JSON.toJSONString(stagePlan));
        TransLog insertLog;
        insertLog=new TransLog();
        insertLog.setAmount(0);
        insertLog.setTransSerial(transSerial);
        insertLog.setBizSerial(transSerial);
        insertLog.setEndStage(stagePlan.getStageNo());
        insertLog.setStageOrderNo(stagePlan.getStageOrderNo());
        insertLog.setMerchDate(new Date());
        insertLog.setTransType("PROFIT");
        insertLog.setResult(TransResultStatus.UNKNOWN.toString());
        insertLog.setReconState(ReconResultStatus.UNRECON.name());
        insertLog.setParentSerial(loanReceiptNo);
        insertLog.setBank(stagePlan.getFund());
        insertLog.setAssetId(stagePlan.getAssetId());
        if(isSettle){
            insertLog.setSubTransType("SETTLE");
            StagePlanExample example=new StagePlanExample();
            example.createCriteria().andStageOrderNoEqualTo(stagePlan.getStageOrderNo())
                    .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            example.setOrderByClause("stage_no asc limit 1");
            insertLog.setBeginStage(stagePlanMapper.selectByExample(example).get(0).getStageNo());
        }else{
            insertLog.setSubTransType("DUE_REPAY");
            insertLog.setBeginStage(stagePlan.getStageNo());
        }
        transLogService.insertSelective(insertLog);
    }
}

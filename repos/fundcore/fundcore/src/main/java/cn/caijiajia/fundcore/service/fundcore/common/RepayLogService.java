package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.req.RepayListsReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.fundcorebo.*;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.cutline.CutLineModelEnum;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.configs.StandGraySwitcher;
import cn.caijiajia.fundcore.service.fundcore.common.inter.IRepayLogService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standard.repay.FundDeductionRecordService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cn.caijiajia.repayengine.common.enums.RepayWay;


import java.math.BigDecimal;
import java.util.*;

import static cn.caijiajia.fundcore.constant.ErrorResponse.ORDER_NO_EMPTY_CODE;
import static cn.caijiajia.fundcore.constant.ErrorResponse.ORDER_NO_EMPTY_MSG;
import static java.util.stream.Collectors.toList;

/**
 * 还款log服务类
 *
 * @Author wangjingyuan
 * @Date 2019-06-04 17:28
 * @Version 1.0
 **/
@Slf4j
@Service
public class RepayLogService implements IRepayLogService {

    private static final String CHANNEL = "channel";

    @Autowired
    private RepayConfigs configs;
    @Autowired
    protected TransLogMapper transLogMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    protected TransLogService transLogService;
    @Autowired
    private StandardGrayChecker standardGrayChecker;
    @Autowired
    private StandGraySwitcher standGraySwitcher;

    @Autowired
    private FundDeductionRecordService fundDeductionRecordService;

    @Autowired
    private JointLoanService jointLoanService;


    /**
     * AUTO_DEDUCT("(系统)自动批扣"),
     * MANUAL_REPAY("(用户)主动还款"),
     * MANUAL_DEDUCT("人工扣款"),
     * AO_OFFLINE("(数禾对公)线下还款"),
     * 入库还款记录
     *
     * @param repayReq 还款请求参数
     * @param syncFlow 是否同步流程
     */
    @Transactional(rollbackFor = Exception.class)
    public String preRepayInfo(RepayReq repayReq, Boolean syncFlow) {
        repayReq.setOrderNo(repayReq.getStagePlans().get(0).getStageOrderNo());
        StageOrder order = stageOrderService.getStageOrderWithBLOBByStageOrderNo(repayReq.getOrderNo());
        OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(order.getId(), order.getExtend());
        createRepayTransLog(repayReq, order, orderExtendBo);
        return createBizFlowTask(repayReq, order, orderExtendBo, syncFlow);
    }

    @Transactional(rollbackFor = Exception.class)
    public void preRepayInfoList(RepayListsReq repayListsReq) {
        createRepayTransLog(repayListsReq);
        createBizFlowTask(repayListsReq);
    }

    /**
     * 创建还款交易记录
     *
     * @param repayReq
     */
    public void createRepayTransLog(RepayReq repayReq, StageOrder stageOrder, OrderExtendBo orderExtendBo) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(repayReq.getBizSerial());
        transLog.setUid(repayReq.getUid());
        transLog.setBeginStage(repayReq.getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).min(Integer::compareTo).get());
        transLog.setEndStage(repayReq.getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).max(Integer::compareTo).get());
        transLog.setStageOrderNo(repayReq.getStagePlans().get(0).getStageOrderNo());
        transLog.setAmount(repayReq.getRepayTotal());
        transLog.setTransType(TranType.REPAY.toString());
        if (RepayTypeEnum.OFFLINE.equals(repayReq.getRepayTypeEnum())) {
            transLog.setSubTransType(repayReq.getBank() + "_" + TranType.OFFLINE_REPAY.toString());
        } else {
            transLog.setSubTransType(repayReq.getBank() + "_" + TranType.REPAY.toString());
        }
        //新增交易流水号
        if (repayReq.getExt() != null) {
            if (repayReq.getExt().containsKey("merchSerial")) {
                String merchSerial = repayReq.getExt().getString("merchSerial");
                //还款流水号
                transLog.setBatchNo(merchSerial);
            }
            if (repayReq.getExt().containsKey("settle")) {
                //备用字段存放是否结清标示
                transLog.setRsv1(repayReq.getExt().getBoolean("settle") != null &&
                        repayReq.getExt().getBoolean("settle") ? "1" : "0");
            }
            if (repayReq.getExt().containsKey("repayWay")) {
                transLog.setRespCode(repayReq.getExt().getString("repayWay"));
            }
            if (repayReq.getExt().containsKey("repayTime")) {
                transLog.setMerchDate(repayReq.getExt().getDate("repayTime"));
            }
        }
        transLog.setResult(TransResultStatus.UNKNOWN.toString());
        transLog.setBank(repayReq.getBank());
        transLog.setAssetId(stageOrder.getAssetId());
        transLog.setCardNo(repayReq.getCardNo());
        transLog.setDeductChannel("DOCKING".equalsIgnoreCase(repayReq.getExt().getString(CHANNEL)) ?
                repayReq.getBank() : repayReq.getExt().getString(CHANNEL));
        // 联合贷扣款渠道为小贷
        if (jointLoanService.isJointLoan(orderExtendBo)) {
            transLog.setDeductChannel(orderExtendBo.getLeadBank());
        }
        log.info("{}调用Repay插入translog数据:{}", repayReq.getBizSerial(), JSON.toJSONString(transLog));
        this.transLogService.insertSelective(transLog);
    }

    /**
     * 创建多订单还款交易记录
     *
     * @param repayListsReq
     */
    protected void createRepayTransLog(RepayListsReq repayListsReq) {
        TransLog transLog = new TransLog();
        transLog.setParentSerial(repayListsReq.getBizSerial());
        transLog.setUid(repayListsReq.getUid());
        transLog.setTransType(TranType.REPAY.toString());
        transLog.setResult(TransResultStatus.UNKNOWN.toString());
        transLog.setBank(repayListsReq.getBank());
        transLog.setCardNo(repayListsReq.getCardNo());
        transLog.setDeductChannel(repayListsReq.getBank());
        Map<String, List<RepayListsReq.StagePlanBo>> stagePlanListsMap = repayListsReq.getStagePlanListsMap();
        if (RepayTypeEnum.OFFLINE.equals(repayListsReq.getRepayTypeEnum())) {
            transLog.setSubTransType(repayListsReq.getBank() + "_" + TranType.OFFLINE_REPAY.name());
        } else {
            transLog.setSubTransType(repayListsReq.getBank() + "_" + TranType.REPAY.name());
        }
        stagePlanListsMap.forEach((key, value) -> {
            transLog.setTransSerial(UUID.randomUUID().toString());
            transLog.setStageOrderNo(key);
            transLog.setBizSerial(repayListsReq.getBizSerial() + "_" + key);
            List<RepayListsReq.StagePlanBo> sortedStagePlanBos = value.stream()
                    .sorted(Comparator.comparing(RepayListsReq.StagePlanBo::getStage)).collect(toList());
            transLog.setBeginStage(sortedStagePlanBos.get(0).getStage());
            transLog.setEndStage(sortedStagePlanBos.get(sortedStagePlanBos.size() - 1).getStage());
            transLog.setAmount(getRepayListActualAmount(sortedStagePlanBos));
            this.transLogService.insertTransLog(transLog);
        });
    }

    /**
     * 创建决策任务
     *
     * @param req
     * @param syncFlow 是否同步流程
     */
    private String createBizFlowTask(RepayReq req, StageOrder order, OrderExtendBo orderExtendBo, Boolean syncFlow) {
        String orderNo = req.getStagePlans().get(0).getStageOrderNo();

        String repayFlowKeyGray = standGraySwitcher.getRepayFlowKeyGray(order.getFund(), order.getUid());

        String bsKey = repayFlowKeyGray != null ? repayFlowKeyGray : getRepayBsKey(req.getBank(), order.getAssetId());

        RepayWay repayWay = req.getExt() != null && req.getExt().containsKey("repayWay") ? RepayWay.valueOf(req.getExt().getString("repayWay")) : null;
        // 资方业务流输入项
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecisionByRepayTypeAndAssetId(req.getBank(), order.getAssetId(), RepayWay.AUTO_DEDUCT.equals(repayWay) ? repayWay.name() : BizSupportEnum.REPAY.name());
        req.getStagePlans().sort(Comparator.comparing(RepayReq.StagePlanBo::getStage));
        List<Integer> stageNos = req.getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(toList());
        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder().bizSupport(BizSupportEnum.REPAY).bizSerial(req.getBizSerial())
                .loanNo(order.getLoanReceiptNo())
                .settle(req.getExt().getBoolean("settle"))
                .assetId(order.getAssetId())
                .uid(req.getUid())
                .bank(req.getBank())
                .stageNoList(stageNos)
                .repayReq(req).orderNo(orderNo).dataJson(new JSONObject())
                .repayWay(repayWay)
                .transType(TransType.REPAY.name())
                .guaranteeModel(order.getGuaranteeModel())
                // 是否断直连，一个是联保断直连，一个是朴道断直连
                .cutLineUnionFlag(Objects.equals(CutLineModelEnum.CUT_LINE_MODE_UNION.getModel(), order.getGuaranteeModel()) || Objects.equals(CutLineModelEnum.CUT_LINE_MODE.name(), order.getLoanOrg()))
                // 还款校验灰度标志
                .repayCheckGrayFlag(standardGrayChecker.support(StandardBusinessTypeEnum.REPAY_CHECK.name(), order.getFund(), order.getUid(), order.getAssetId()))
                // 合作主体
                .collaborativeEntity(order.getCollaborativeEntity())
                .vcodePostpositionAsset(syncFlow)
                .build();

        bo.setJointLoan(jointLoanService.isJointLoan(orderExtendBo));
        // 是否联合贷订单
        if (BooleanUtils.isTrue(bo.getJointLoan())) {
            LendProcessParam lendProcessParam = JSONObject.parseObject(order.getRespInfo(), LendProcessParam.class);
            bo.setLeadBank(orderExtendBo.getLeadBank());
            bo.setCreditNo(lendProcessParam.getLeadBankBo().getCreditNo());
            // 试算节点、判断使用。
            facts.put("jointLoan", YesNoEnum.YES.name());
        }

        bizFlowFactory.createBizFlow(bsKey, req.getBizSerial(), facts, bo);

        // 保存资方扣款记录
        fundDeductionRecordService.saveFundDeductionRecordFormRepay(bo);
        return bsKey;
    }

    private void createBizFlowTask(RepayListsReq req) {
        String orderNo = req.getStagePlanListsMap().entrySet().stream().findFirst().map(Map.Entry::getKey).orElse(null);
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        if (order == null) {
            throw new CjjClientException(ORDER_NO_EMPTY_CODE, ORDER_NO_EMPTY_MSG);
        }
        String assetId = order.getAssetId();
        Map<String, Object> facts = bankBizDecisionService
                .getBankBizDecisionByRepayTypeAndAssetId(req.getBank(), order.getAssetId(), BizSupportEnum.REPAY.name());
        // 还款上下文
        RepayListTransBo bo = RepayListTransBo.builder().bizSupport(BizSupportEnum.REPAY).bizSerial(req.getBizSerial())
                .stagePlanListsMap(JSON.parseObject(JSONObject.toJSONString(req.getStagePlanListsMap()), new TypeReference<Map<String, List<RepayListsReq.StagePlanBo>>>() {
                }))
                .uid(req.getUid())
                .bank(req.getBank())
                .assetId(assetId)
                .repayListsReq(req)
                .transType(TransType.REPAY.name())
                .collaborativeEntity(order.getCollaborativeEntity())
                .build();
        bizFlowFactory.createBizFlow(getRepayListBsKey(req.getBank()), req.getBizSerial(), facts, bo);
    }

    private String getRepayBsKey(String bank, String assetId) {
        if (Strings.isNullOrEmpty(assetId)) {
            return configs.getRepayBizkey().get(bank);
        }

        String bsKey = getRepayBsKey(bank + "." + assetId, null);
        if (Strings.isNullOrEmpty(bsKey)) {
            return getRepayBsKey(bank, null);
        }
        return bsKey;
    }

    private String getRepayListBsKey(String bank) {
        return configs.getRepayBizkey().get(bank + "_LIST");
    }

    /**
     * 更新还款计划的资方状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {
        String orderNo = Optional.ofNullable(result.getOrderNo()).orElseGet(() -> repayTransBo.getRepayReq().getOrderNo());
        List<Integer> planNos = Optional.ofNullable(result.getPlanNos()).orElseGet(() -> Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage));
        Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());
        // 更新资方还款状态
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andStageOrderNoEqualTo(orderNo).andStageNoIn(planNos)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        StagePlan updateStagePlan = new StagePlan();
        updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
        updateStagePlan.setFundRepaidTime(repayTime);
        stagePlanService.updateStagePlanSelective(updateStagePlan, example);
        // 如果还款计划全部结清，则订单结清
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setFundRepayTime(repayTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
    }

    /**
     * 更新还款计划的资方状态
     */
    @Transactional(rollbackFor = Exception.class)
    public StatusEnum updateStagePlanFundStatusToSuc(RepayResult result, RepayTransBo repayTransBo) {
        String orderNo = Optional.ofNullable(result.getOrderNo()).orElseGet(() -> repayTransBo.getRepayReq().getOrderNo());
        List<Integer> planNos = Optional.ofNullable(result.getPlanNos()).orElseGet(() -> Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage));
        Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(orderNo, planNos);
        stagePlans.stream().forEach(plan -> {
            BigDecimal interest = repayTransBo.getRepayTrialResp().getInterest();
            StagePlan updatePlan = new StagePlan();
            if (plan.getStageNo().equals(Collections.min(planNos))) {
                updatePlan.setId(plan.getId());
                updatePlan.setInterest(interest.intValue());
                updatePlan.setTotalAmount(plan.getPrincipal() + interest.intValue());
                updatePlan.setActualAmount(plan.getPrincipal() + interest.intValue());
            } else {
                updatePlan.setId(plan.getId());
                updatePlan.setInterest(0);
                updatePlan.setTotalAmount(plan.getPrincipal());
                updatePlan.setActualAmount(plan.getPrincipal());
            }
            updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updatePlan.setFundRepaidTime(repayTime);
            stagePlanService.updateStagePlanSelective(updatePlan);
        });
        // 如果还款计划全部结清，则订单结清
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setFundRepayTime(repayTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
        return StatusEnum.SUCCESS;
    }

    @Transactional(rollbackFor = Exception.class)
    public void sysTransLogs(Date date) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = transLogExample.createCriteria()
                .andTransTypeEqualTo(ReconType.REPAY.toString())
                .andResultEqualTo(TransResultStatus.UNKNOWN.toString())
                .andCreatedAtGreaterThanOrEqualTo(new DateTime(date).plusDays(-2).withTimeAtStartOfDay().toDate());
        if (transLogService.getCommonSwitch()) {
            criteria.andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        }
        List<TransLog> transLogs = this.transLogMapper.selectByExample(transLogExample);
        transLogs.forEach(transLog -> {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo());
            Integer stageNo = transLog.getBeginStage();
            if (transLog.getEndStage().equals(stageOrder.getTotalStage())) {
                stageNo = transLog.getEndStage();
            }
            StagePlan stagePlan = stagePlanService.getStagePlan(stageOrder.getStageOrderNo(), stageNo);
            if (stagePlan != null) {
                if (stagePlan.getFundStatus().equals(StageOrderStatus.PAY_OFF.toString())) {
                    log.info("translog sys,bizSerial:{}", transLog.getBizSerial());
                    TransLog updateTransLog = new TransLog();
                    updateTransLog.setMerchDate(stagePlan.getFundRepaidTime());
                    updateTransLog.setResult(TransResultStatus.SUCCESS.toString());
                    updateTransLog.setTransSerial(transLog.getTransSerial());
                    transLogService.updateByPrimaryKeySelective(updateTransLog);

                    BfFlowInfo bfFlowInfo = new BfFlowInfo();
                    bfFlowInfo.setExecStatus(TransResultStatus.SUCCESS.toString());
                    BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
                    bfFlowInfoExample.createCriteria().andBizSerialEqualTo(transLog.getBizSerial());
                    bfFlowInfoMapper.updateByExampleSelective(bfFlowInfo, bfFlowInfoExample);
                }
            }
        });

    }

    /**
     * @param stagePlans           本次还款的期次
     * @param repayTime            还款成功时间
     * @param realRepayTotalAmount 本次还款总金额
     * @param isSplit              是否拆分
     */
    public void updateStagePlanWhenRepaySuccess(final boolean isSplit, final List<StagePlan> stagePlans, final Date repayTime, final Integer realRepayTotalAmount) {

        if (CollectionUtils.isEmpty(stagePlans)) {
            log.warn("还款计划列表为空，请检查程序");
            return;
        }

        int surplusPrincipal = stagePlans.stream().mapToInt(StagePlan::getPrincipal).sum();

        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));

        stagePlans.forEach(stagePlan -> {

            StagePlan selective = new StagePlan();
            selective.setId(stagePlan.getId());
            selective.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            selective.setFundRepaidTime(repayTime);
            selective.setActualAmount(calculateActualAmount(isSplit, stagePlans.get(0).getStageNo(), realRepayTotalAmount, surplusPrincipal, stagePlan));
            stagePlanService.updateStagePlanSelective(selective);

        });


    }


    /**
     * 计算actual_amount值，如果不拆分，则返回 realRepayTotalAmount 实还总金额；如果拆分（isSplit=true）,则执行如下规则举例：
     * <p>
     * eg. : realRepayTotalAmount=3020
     * <p>
     * 期数-----本金-----actual_amount
     * |      |       |
     * |      |       |
     * 1-----1000-----1020
     * |      |       |
     * |      |       |
     * 2-----1000-----1000
     * |      |       |
     * |      |       |
     * 3-----1000-----1000
     *
     * @param isSplit
     * @param firstStageNo
     * @param realRepayTotalAmount
     * @param stagePlan
     * @return
     */
    public Integer calculateActualAmount(final boolean isSplit, final Integer firstStageNo, final Integer realRepayTotalAmount, final Integer surplusPrincipal, final StagePlan stagePlan) {
        if (!isSplit) {
            return realRepayTotalAmount;
        }

        if (firstStageNo.equals(stagePlan.getStageNo())) {
            return stagePlan.getPrincipal() + (realRepayTotalAmount - surplusPrincipal);
        } else {
            return stagePlan.getPrincipal();
        }

    }

    /**
     * 针对多订单还款 获取单笔订单的还款金额
     *
     * @return
     */
    public Integer getRepayListActualAmount(List<RepayListsReq.StagePlanBo> stagePlanBos) {
        if (CollectionUtils.isNotEmpty(stagePlanBos)) {
            int sum = 0;
            for (RepayListsReq.StagePlanBo s : stagePlanBos) {
                sum += s.getRepayTotal();
            }
            return sum;
        }
        return null;
    }

    @Override
    public String getBank() {
        return "DEFAULT";
    }

}

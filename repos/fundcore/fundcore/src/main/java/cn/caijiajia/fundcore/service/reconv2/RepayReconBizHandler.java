package cn.caijiajia.fundcore.service.reconv2;

import cn.caijiajia.bankgateway.common.constant.ReconDifType;
import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.framework.exceptions.RepayReconBizException;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.creditlimit.CreditLimitAccountantContext;
import cn.caijiajia.fundcore.bo.reconv2.ClearingSettlementPlanSummaryMqBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.sparkling.RepaySparklingRepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.reconv2.checker.ReconChecker;
import cn.caijiajia.fundcore.service.reconv2.prehandler.RepayReconPreHandlerFactory;
import cn.caijiajia.fundcore.service.reconv2.repay.assembler.RepayPlanAssemblerFactory;
import cn.caijiajia.fundcore.service.reconv2.repay.processor.RepayPlanProcessorFactory;
import cn.caijiajia.fundcore.service.reconv2.verifier.ReconVerifierFactory;
import cn.caijiajia.fundcore.service.standard.creditlimit.CreditLimitAccountantHandler;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.bo.reconv2.*;
import cn.caijiajia.fundrecon.enums.*;
import cn.caijiajia.fundrecon.service.reconv2.reconhandler.biz.BaseRepayReconBizHandler;
import cn.caijiajia.fundrecon.service.reconv2.service.FundRepayReconService;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author MJC
 * @create 2022/7/27
 * @desc 还款对账处理器
 **/
@Slf4j
@Service
public class RepayReconBizHandler extends BaseRepayReconBizHandler<FundCoreRepayReconContext> {


    @Autowired
    protected StageOrderService stageOrderService;
    @Autowired
    protected RepayPlanService repayPlanService;
    @Autowired
    protected DistributedLock distributedLock;
    @Autowired
    protected ReconVerifierFactory reconVerifierFactory;
    @Autowired
    protected RepayPlanAssemblerFactory repayPlanAssemblerFactory;
    @Autowired
    protected RepayPlanProcessorFactory repayPlanProcessorFactory;
    @Autowired
    protected ClearingConfigs clearingConfigs;
    @Autowired
    protected TransLogService transLogService;
    @Autowired
    protected RepaySparklingRepayPlanService repaySparklingRepayPlanService;
    @Autowired
    protected CreditLimitAccountantHandler creditLimitAccountantHandler;
    @Autowired
    protected RepayReconPreHandlerFactory repayReconPreHandlerFactory;
    @Autowired
    protected ReconChecker reconChecker;
    @Autowired
    private CommReconService commReconService;
    @Autowired
    protected FundRepayReconService fundRepayReconService;
    @Autowired
    protected ReconCounter reconCounter;
    @Autowired
    protected ReconMqSender mqSender;

    /**
     * 上下文数据准备
     *
     * @param context
     * @param lineContext
     * @return
     */
    @Override
    public FundCoreRepayReconContext before(FileReconContext context, RepayReconLineContext lineContext) {
        FundCoreRepayReconContext repayReconContext = null;
        try {
            RepayReconBo reconBo = lineContext.getReconBo();
            repayReconContext = new FundCoreRepayReconContext();
            StageOrder matchOrder = commReconService.getStageOrder(reconBo.getBankTransNo());
            List normalOrderStatus = Arrays.asList(StageOrderStatus.PAY_OFF.name(), StageOrderStatus.LENDING.name());
            if (!normalOrderStatus.contains(matchOrder.getFundStatus())) {
                throw new RepayReconBizException("标准化还款对账，订单状态异常");
            }

            boolean skipUpdateData = skipUpdateData(matchOrder, reconBo);
            repayReconContext.setReconType(context.getReconType());
            repayReconContext.setBank(context.getBank());
            repayReconContext.setAssetId(context.getAssetId());
            repayReconContext.setStageOrder(matchOrder);
            repayReconContext.setSkipUpdateData(skipUpdateData);
            if (skipUpdateData) {
                log.warn("标准化还款对账，仅落表不处理,{}", JSON.toJSONString(reconBo));
                return repayReconContext;
            }
            repayReconContext.setForceScene(context.getForceScene());
            String lockKey = ClearingCommonHelper.lockKey(matchOrder.getFund(), matchOrder.getStageOrderNo());
            repayReconContext.setLockKey(lockKey);
            distributedLock.lock(lockKey);

            preSetTransLog(repayReconContext, reconBo);

            // 对对账行数据进行预处理，使其符合标准对账行数据规则
            preHandReconBo(matchOrder, lineContext, repayReconContext);

            Map<Integer, RepayPlanItemBo> origRepayPlanMap = new HashMap<>();
            RepayPlanItemBo origRepayPlan = repayPlanService.getRepayPlan(matchOrder.getId().longValue(), reconBo.getStageNo());
            if (origRepayPlan == null) {
                log.warn("标准化还款对账，无对应还款计划数据,{}", reconBo.getBankRepayNo());
                throw new RepayReconBizException("标准化还款对账，无对应还款计划数据");
            }
            repayReconContext.setReconBoByTransNos(lineContext.getReconBoByTransNos());
            repayReconContext.setReconBo(reconBo);

            origRepayPlanMap.put(origRepayPlan.getStageNo(), origRepayPlan);
            repayReconContext.setOrigRepayPlanMap(origRepayPlanMap);
            log.info("标准化还款对账，准备数据完成,{}", JSON.toJSONString(repayReconContext));
        } catch (Exception e) {
            // 异常场景， 如果已经加锁，则需要解锁并清除key
            if (StringUtils.isNotBlank(repayReconContext.getLockKey())) {
                distributedLock.unlock(repayReconContext.getLockKey());
                repayReconContext.setLockKey(null);
            }
            throw new RuntimeException(e);
        }
        return repayReconContext;
    }

    private void preSetTransLog(FundCoreRepayReconContext repayReconContext, RepayReconBo reconBo) {
        try {
            StageOrder stageOrder = repayReconContext.getStageOrder();
            TransLog transLog = transLogService.notReconBySerialNo(reconBo.getBankRepayNo(), stageOrder.getStageOrderNo());
            repayReconContext.setTransLog(transLog);
        } catch (Exception e) {
            log.warn("RepayReconBizHandler获取transLog失败,{}", JSONObject.toJSONString(reconBo), e);
        }
    }

    /**
     * 对对账行数据进行预处理，使其符合标准对账行数据规则
     *
     * @param stageOrder
     * @param lineContext
     * @param repayReconContext
     */
    private void preHandReconBo(StageOrder stageOrder, RepayReconLineContext lineContext, FundCoreRepayReconContext repayReconContext) {
        repayReconPreHandlerFactory.preHand(stageOrder, lineContext, repayReconContext);
    }

    /**
     * 差异比对
     *
     * @param pair
     * @param lineContext
     * @return
     */
    @Override
    public FundReconDifLog contrast(Pair<FileReconContext, FundCoreRepayReconContext> pair, RepayReconLineContext lineContext) {
        RepayReconBo reconBo = lineContext.getReconBo();
        FundReconDifLog fundReconDifLog = new FundReconDifLog();
        FundCoreRepayReconContext right = pair.getRight();
        if (right == null || right.getStageOrder() == null) {
            fundReconDifLog.setLoanReceiptNo(reconBo.getBankTransNo());
            fundReconDifLog.setType(ReconDifType.HB_SINGLE_OUT);
            fundReconDifLog.setOrderDate(reconBo.getReconDate());
            return fundReconDifLog;
        }
        reconBo.setAssetId(right.getStageOrder().getAssetId());
        fundReconDifLog = reconVerifierFactory.findVerifier(pair.getLeft()).contrast(right, reconBo);
        log.info("标准化还款对账，输出差异,{}", JSON.toJSONString(fundReconDifLog));
        assemble(right, reconBo);
        log.info("标准化还款对账，数据组装,{}", JSON.toJSONString(right));
        return fundReconDifLog;
    }


    /**
     * 开始进行还款对账落表数据组装
     *
     * @param right
     * @param reconBo
     */
    private void assemble(FundCoreRepayReconContext right, RepayReconBo reconBo) {
        if (right.isSkipUpdateData()) {
            return;
        }
        if (!RepayReconTransStatus.S.name().equals(reconBo.getTransStatus()) || reconBo.getTransDate() == null) {
            throw new RepayReconBizException("标准化还款对账,对账数据不规范，丢弃");
        }
        repayPlanAssemblerFactory.findAssembler(right, reconBo).assemble(right, reconBo);
    }


    @Override
    protected void updateBizData(FundCoreRepayReconContext right, FundReconDifLog difLog) {
        if (right.isSkipUpdateData()) {
            return;
        }
        repayPlanProcessorFactory.findProcessor(right).process(right);
        if (right.getTransLog() == null) {
            return;
        }
        if (difLog != null) {
            transLogService.updateRepayReconResult(right.getTransLog().getTransSerial(), ReconResultStatus.FAIL);
        } else {
            transLogService.updateRepayReconResult(right.getTransLog().getTransSerial(), ReconResultStatus.SUCCESS);
        }
    }

    /**
     * finally块中调用，目前用于解除分布式锁
     *
     * @param pair
     */
    @Override
    public void after(Pair<FileReconContext, FundCoreRepayReconContext> pair, FundReconDifLog difLog, RepayReconLineContext lineContext) {
        FundCoreRepayReconContext right = pair.getRight();
        if (StringUtils.isNotBlank(right.getLockKey())) {
            distributedLock.unlock(right.getLockKey());
        }
        if (right.isSkipUpdateData()) {
            return;
        }
        Map<Integer, RepayPlanItemBo> origRepayPlanMap = right.getOrigRepayPlanMap();
        if (CollectionUtils.isNotEmpty(right.getChangeRepayPlanList())) {
            StageOrder stageOrder = right.getStageOrder();
            for (RepayPlanItemBo repayPlanItemBo : right.getChangeRepayPlanList()) {
                repaySparklingRepayPlanService.sendSettlementNotify(stageOrder, origRepayPlanMap.get(repayPlanItemBo.getStageNo()), repayPlanItemBo);
            }
        }

        // 更新额度
        updateCreditLimit(pair.getRight().getStageOrder());
    }

    private void updateCreditLimit(StageOrder stageOrder) {
        if (stageOrder == null) {
            return;
        }
        creditLimitAccountantHandler.handle(CreditLimitAccountantContext.builder().assetId(stageOrder.getAssetId()).mUid(stageOrder.getUid()).mBank(stageOrder.getFund()).build());
    }


    @Override
    public boolean support(FileReconContext context) {
        return Arrays.asList(ReconFileType.REPAY, ReconFileType.COMPENSATORY, ReconFileType.BUYBACK).contains(context.getReconType());
    }

    protected boolean skipUpdateData(StageOrder stageOrder, RepayReconBo reconBo) {
        return reconChecker.skipUpdateData(stageOrder.getAssetId(), reconBo.getActualType(), stageOrder.getFund());
    }

    @Override
    public void reconDoneBizAfter(FileReconContext context) {
        Set<String> counterAssetId = reconCounter.getCounterAssetId(context.getBank(), context.getReconOrderDate());
        if (CollectionUtils.isEmpty(counterAssetId)) {
            return;
        }
        counterAssetId.forEach(assetId -> {
            reconPlanStatistic(assetId, context);
        });

    }

    /**
     *  @desc  ：对账 分期计划统计
     *  @auth  ：majc 
     *  @date  ：2024/5/6
     **/
    private void reconPlanStatistic(String assetId, FileReconContext context) {
        try {
            for (RepayActualType repayActualType : RepayActualType.values()) {
                Integer counter = reconCounter.getCounter(assetId, context.getReconOrderDate(), repayActualType.name());
                if (counter <= 0) {
                    continue;
                }
                RepayReconCondition repayReconCondition = RepayReconCondition.builder()
                        .reconDate(context.getReconOrderDate())
                        .reconType(context.getReconType().name())
                        .bank(context.getBank())
                        .assetId(assetId)
                        .reconFlowStatus(ReconFlowStatus.S)
                        .reconResultType(ReconResultType.SUCCESS)
                        .actualType(repayActualType.name())
                        .build();

                Long assetIdTotalAmount = fundRepayReconService.sumByCondition(repayReconCondition);
                sendSettlementPlanSummaryMq(context,assetId, repayActualType,counter,assetIdTotalAmount);
            }
        } catch (Exception e) {
            log.warn("标准化还款对账,发送结算分期汇总消息异常,{}", JSONObject.toJSONString(context), e);
        }
    }

    /**
     * 发送 结算分级计划汇总
     * @param context
     * @param assetId
     * @param repayActualType
     * @param counter
     * @param assetIdTotalAmount
     */
    private void sendSettlementPlanSummaryMq(FileReconContext context, String assetId, RepayActualType repayActualType, Integer counter, Long assetIdTotalAmount) {
        try {
            ClearingSettlementPlanSummaryMqBo build = ClearingSettlementPlanSummaryMqBo.builder()
                    .bizDate(DateUtils.dateToString(context.getReconOrderDate(), DateStyle.YYYYMMDD))
                    .bank(context.getBank())
                    .assetId(assetId)
                    .actualLabel(repayActualType.name())
                    .stageTotal(counter)
                    .reconChangeTotalAmt(assetIdTotalAmount)
                    .build();
            log.info("标准化还款对账,发送结算分期汇总消息:{}",JSONObject.toJSONString(build));
            mqSender.sendSettlementPlanSummaryMessage(build);
        } catch (Exception e) {
            log.warn("标准化还款对账,发送结算分期汇总消息异常,{}", JSONObject.toJSONString(context), e);
        }
    }
}

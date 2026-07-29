package cn.caijiajia.fundcore.service.reconv2;

import cn.caijiajia.bankgateway.common.constant.ReconDifType;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.framework.exceptions.RepayReconBizException;
import cn.caijiajia.fundcore.bo.clearing.jointloan.SubRepayPlanItemBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.domain.SubLoanReceipt;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubRepayPlanService;
import cn.caijiajia.fundcore.service.reconv2.repay.assembler.RepayPlanAssemblerFactory;
import cn.caijiajia.fundcore.service.reconv2.repay.processor.RepayPlanProcessorFactory;
import cn.caijiajia.fundcore.service.reconv2.verifier.ReconVerifierFactory;
import cn.caijiajia.fundrecon.bo.reconv2.FileReconContext;
import cn.caijiajia.fundrecon.bo.reconv2.FundReconDifLog;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconLineContext;
import cn.caijiajia.fundrecon.constant.FileReconConstant;
import cn.caijiajia.fundrecon.enums.ReconFileType;
import cn.caijiajia.fundrecon.enums.ReconFlowStatus;
import cn.caijiajia.fundrecon.service.reconv2.reconhandler.biz.BaseRepayReconBizHandler;
import cn.caijiajia.fundrecon.service.reconv2.service.SubFundRepayReconService;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2022/7/27
 * @desc 还款对账处理器
 **/
@Slf4j
@Service
public class SubRepayReconBizHandler extends BaseRepayReconBizHandler<FundCoreRepayReconContext> {

    @Autowired
    protected SubRepayPlanService subRepayPlanService;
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
    private CommReconService commReconService;
    @Autowired
    protected SubFundRepayReconService subFundRepayReconService;


    /**
     * 上下文数据准备
     *
     * @param context
     * @param lineContext
     * @return
     */
    @Override
    public FundCoreRepayReconContext before(FileReconContext context, RepayReconLineContext lineContext) {
        FundCoreRepayReconContext repayReconContext;
        try {
            RepayReconBo reconBo = lineContext.getReconBo();

            repayReconContext = new FundCoreRepayReconContext();

            SubLoanReceipt subLoanReceipt = commReconService.getSubLoanReceipt(reconBo.getSubAssetId(), reconBo.getSubLoanReceiptNo());
            List<String> normalOrderStatus = Arrays.asList(StageOrderStatus.PAY_OFF.name(), StageOrderStatus.LENDING.name());
            if (!normalOrderStatus.contains(subLoanReceipt.getFundStatus())) {
                throw new RepayReconBizException("标准化还款对账，订单状态异常");
            }

            // 设置子资方
            reconBo.setSubFund(subLoanReceipt.getSubFund());

            repayReconContext.setReconType(context.getReconType());
            repayReconContext.setBank(context.getBank());
            repayReconContext.setAssetId(subLoanReceipt.getAssetId());
            repayReconContext.setSubFund(subLoanReceipt.getSubFund());
            repayReconContext.setSubLoanReceipt(subLoanReceipt);

            repayReconContext.setForceScene(context.getForceScene());

            Map<Integer, SubRepayPlanItemBo> origRepayPlanMap = new HashMap<>();
            SubRepayPlanItemBo originSubRepayPlanItemBo = subRepayPlanService.querySubRepayPlanByLoanNoAndStageNo(subLoanReceipt.getSubLoanReceiptNo(), subLoanReceipt.getSubFund(), reconBo.getStageNo());
            if (originSubRepayPlanItemBo == null) {
                log.warn("标准化还款对账，无对应还款计划数据,{}", reconBo.getBankRepayNo());
                throw new RepayReconBizException("标准化还款对账，无对应还款计划数据");
            }

            repayReconContext.setReconBoByTransNos(lineContext.getReconBoByTransNos());
            repayReconContext.setReconBo(reconBo);

            // 【分期号】 对应 【表还款计划数据】
            origRepayPlanMap.put(originSubRepayPlanItemBo.getStageNo(), originSubRepayPlanItemBo);
            repayReconContext.setOrigSubRepayPlanMap(origRepayPlanMap);
            log.info("标准化还款对账，准备数据完成,{}", JSON.toJSONString(repayReconContext));
        } catch (Exception e) {
            log.warn("子借据标准化还款对账异常", e);
            throw new RuntimeException(e);
        }
        return repayReconContext;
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
        if (right == null || right.getSubLoanReceipt() == null) {
            fundReconDifLog.setLoanReceiptNo(reconBo.getSubLoanReceiptNo());
            fundReconDifLog.setType(ReconDifType.HB_SINGLE_OUT);
            fundReconDifLog.setOrderDate(reconBo.getReconDate());
            return fundReconDifLog;
        }

        // 此处不需要与trans_log对账
        fundReconDifLog = reconVerifierFactory.findVerifier(pair.getLeft()).contrast(right, reconBo);
        log.info("标准化还款对账，输出差异,{}", JSON.toJSONString(fundReconDifLog));

        // 落实结金额，并更新还款计划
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
        repayPlanAssemblerFactory.findAssembler(right, reconBo).assemble(right, reconBo);
    }


    @Override
    protected void updateBizData(FundCoreRepayReconContext right, FundReconDifLog difLog) {
        if (right.isSkipUpdateData()) {
            return;
        }
        repayPlanProcessorFactory.findProcessor(right).process(right);

    }

    @Override
    protected void updateReconLine(FileReconContext context, FundReconDifLog difLog, RepayReconLineContext lineContext) {
        subFundRepayReconService.updateReconDone(difLog, lineContext.getReconBo());
        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(lineContext.getUpdateReconIds())) {
            Map<Long, RepayReconBo> repayReconBoMap = lineContext.getReconBoByTransNos().stream().collect(Collectors.toMap(RepayReconBo::getReconId, Function.identity()));
            for (Long reconId : lineContext.getUpdateReconIds()) {
                subFundRepayReconService.updateReconDone(difLog, repayReconBoMap.get(reconId), ReconFlowStatus.I);
            }
        }
    }

    /**
     * finally块中调用，目前用于解除分布式锁
     *
     * @param pair
     */
    @Override
    public void after(Pair<FileReconContext, FundCoreRepayReconContext> pair, FundReconDifLog difLog, RepayReconLineContext lineContext) {

    }



    @Override
    public boolean support(FileReconContext context) {
        return FileReconConstant.JOINT_LOAN_ORDER_SUB.equals(context.getJointLoanOrderType()) && Arrays.asList(ReconFileType.REPAY, ReconFileType.COMPENSATORY, ReconFileType.BUYBACK).contains(context.getReconType());
    }


    @Override
    public void reconDoneBizAfter(FileReconContext context) {
//        Set<String> counterAssetId = reconCounter.getCounterAssetId(context.getBank(), context.getReconOrderDate());
//        if (CollectionUtils.isEmpty(counterAssetId)) {
//            return;
//        }
//        counterAssetId.forEach(assetId -> {
//            reconPlanStatistic(assetId, context);
//        });

    }




    @Override
    public int orderBy() {
        return Level.MIDDLE_LEVEL.getLevel();
    }
}

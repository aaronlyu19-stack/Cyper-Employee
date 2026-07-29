package cn.caijiajia.fundcore.service.reconv2.verifier;

import cn.caijiajia.bankgateway.common.constant.ReconDifType;
import cn.caijiajia.framework.exceptions.RepayReconBizException;
import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.reconv2.checker.ReconChecker;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundrecon.bo.reconv2.FileReconContext;
import cn.caijiajia.fundrecon.bo.reconv2.FundReconDifLog;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.enums.ReconFileType;
import cn.caijiajia.fundrecon.enums.RepayActualType;
import cn.caijiajia.fundrecon.enums.RepayReconTransStatus;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.Map;

/**
 * @author MJC
 * @create 2022/7/27
 * @desc 还款对账 校验数据差异
 **/
@Slf4j
@Service
public class RepayReconVerifier implements IReconVerifier<FundCoreRepayReconContext, RepayReconBo> {


    @Autowired
    protected TransLogService transLogService;
    @Autowired
    protected ReconChecker reconChecker;

    @Override
    public FundReconDifLog contrast(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        StageOrder stageOrder = context.getStageOrder();
        // 校验还款基础数据
        checkReconData(context, reconBo);

        if (!ReconChecker.ifRepay(context, reconBo)) {
            log.info("标准化还款对账，非还款类型的不做差异比对,{}", reconBo.getBankRepayNo());
            return null;
        }
        if (!RepayActualType.BENEFIT.name().equals(reconBo.getActualType()) || !reconChecker.reconVerify(stageOrder.getAssetId())) {
            return null;
        }
        TransLog transLog = transLogService.notReconBySerialNo(reconBo.getBankRepayNo(), stageOrder.getStageOrderNo());
        if (transLog == null) {
            log.info("标准化还款对账，无对应的transLog,上下文：{}", reconBo.getBankRepayNo());
            return buildSingleOut(stageOrder, reconBo);
        }
////        if (ReconResultStatus.SUCCESS.name().equals(transLog.getReconState())) {
////            log.warn("标准化还款对账，已对账，不能再次触发对账,{}", JSON.toJSONString(reconBo));
////            return buildBankDataError(transLog, reconBo);
////        }
//        context.setTransLog(transLog);
//
        Pair<Integer, Boolean> integerBooleanPair = checkDif(transLog, reconBo);
        return buildDif(transLog, reconBo, integerBooleanPair);
    }

    private void checkReconData(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        Map<Integer, RepayPlanItemBo> origRepayPlanMap = context.getOrigRepayPlanMap();
        if (MapUtils.isEmpty(origRepayPlanMap)) {
            return;
        }
        RepayPlanItemBo repayPlanItemBo = origRepayPlanMap.get(reconBo.getStageNo());
        if (StringUtils.isNotBlank(repayPlanItemBo.getRepaidDate())) {
            if (DateUtils.getDayDiff(DateUtils.stringToDate(repayPlanItemBo.getRepaidDate(), DateStyle.YYYY_MM_DD), reconBo.getTransDate()) > 30
                    && DateUtils.getDayDiff(new Date(), reconBo.getTransDate()) > 30) {
                throw new RepayReconBizException("标准化还款对账,交易日期和当前日期的差额绝对值超一个月!");
            }
        }

    }

    private FundReconDifLog buildDif(TransLog transLog, RepayReconBo reconBo, Pair<Integer, Boolean> integerBooleanPair) {
        if (integerBooleanPair.getLeft() == 0 && integerBooleanPair.getRight()) {
            return null;
        }

        FundReconDifLog fundReconDifLog = new FundReconDifLog();
        fundReconDifLog.setLoanReceiptNo(reconBo.getBankTransNo());
        fundReconDifLog.setHbStageOrderNo(transLog.getStageOrderNo());
        fundReconDifLog.setHbStageNo(reconBo.getStageNo());
        fundReconDifLog.setBankOriginalData(JSON.toJSONString(reconBo));
        fundReconDifLog.setHbOriginalData(JSON.toJSONString(transLog));
        fundReconDifLog.setOrderDate(reconBo.getTransDate());
        fundReconDifLog.setReconDifAmount(integerBooleanPair.getLeft());
        if (integerBooleanPair.getLeft() > 0) {
            fundReconDifLog.setType(ReconDifType.AMOUNT_DIF);
        }
        if (!integerBooleanPair.getRight()) {
            fundReconDifLog.setType(ReconDifType.STATUS_DIF);
        }

        if (integerBooleanPair.getLeft() > 0 && !integerBooleanPair.getRight()) {
            fundReconDifLog.setType(ReconDifType.AMOUNT_AND_STATUS_DIF);
        }
        return fundReconDifLog;
    }

    private FundReconDifLog buildSingleOut(StageOrder stageOrder, RepayReconBo reconBo) {
        FundReconDifLog fundReconDifLog = new FundReconDifLog();
        fundReconDifLog.setLoanReceiptNo(reconBo.getBankTransNo());
        fundReconDifLog.setHbStageOrderNo(stageOrder.getStageOrderNo());
        fundReconDifLog.setHbStageNo(reconBo.getStageNo());
        fundReconDifLog.setType(ReconDifType.HB_SINGLE_OUT);
        fundReconDifLog.setBankOriginalData(JSON.toJSONString(reconBo));
        fundReconDifLog.setOrderDate(reconBo.getTransDate());
        return fundReconDifLog;
    }

    private FundReconDifLog buildBankDataError(TransLog transLog, RepayReconBo reconBo) {
        FundReconDifLog fundReconDifLog = new FundReconDifLog();
        fundReconDifLog.setLoanReceiptNo(reconBo.getBankTransNo());
        fundReconDifLog.setHbStageOrderNo(transLog.getStageOrderNo());
        fundReconDifLog.setHbStageNo(reconBo.getStageNo());
        fundReconDifLog.setType(ReconDifType.BANK_DATA_ERROR);
        fundReconDifLog.setBankOriginalData(JSON.toJSONString(reconBo));
        fundReconDifLog.setHbOriginalData(JSON.toJSONString(transLog));
        fundReconDifLog.setOrderDate(reconBo.getTransDate());
        return fundReconDifLog;
    }


    private Pair<Integer, Boolean> checkDif(TransLog transLog, RepayReconBo reconBo) {
        int difAmount = Math.abs(IntegerMathUtil.minus(reconBo.getTransTotalAmount(), transLog.getAmount()));
        boolean ifHbSuccess = TransResultStatus.SUCCESS.name().equals(transLog.getResult());
        boolean ifBankSuccess = RepayReconTransStatus.S.name().equals(reconBo.getTransStatus());
        return Pair.of(difAmount, (ifHbSuccess == ifBankSuccess));
    }


    @Override
    public boolean support(FileReconContext context) {
        return Arrays.asList(ReconFileType.REPAY, ReconFileType.COMPENSATORY, ReconFileType.BUYBACK).contains(context.getReconType());
    }

    @Override
    public int orderBy() {
        return Level.BASIC_LEVEL.getLevel();
    }
}

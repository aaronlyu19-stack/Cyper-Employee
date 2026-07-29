package cn.caijiajia.fundcore.service.fundcore.repay.pay.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.BatchJobStatus;
import cn.caijiajia.fundcore.domain.BatchJobStatusKey;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.BatchJobStatusService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.factory.RepayTrialCustomFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepaySplitAccountService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.fundcore.constant.BatchJobType.PLAN_BATCH_JOB_TYPE;
import static java.util.stream.Collectors.toList;

/**
 * 根据还款计划查询分账金额
 *
 * @Author wangjingyuan
 * @Date 2020/5/27 3:59 下午
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.YILLION, supportBanks = {BankEnum.BQDBANK,BankEnum.YLYXBANK})
public class RepaySplitAccountByStagePlanService implements IRepaySplitAccountService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayTrialCustomFactory repayTrialCustomFactory;
    @Autowired
    private BatchJobStatusService batchJobStatusService;

    /**
     * 计算还款金额
     *
     * @param repayReq
     * @return
     */
    @Override
    public List<Integer> repaySplitAmount(RepayReq repayReq) {
        String orderNo = repayReq.getOrderNo();
        // 查询所有还款计划
        List<Integer> stageNos = repayReq.getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(orderNo, stageNos);
        Integer repayAmount = null;
        // 如果为提前结清则进行试算
        if (stagePlanService.settleAdvance(stagePlans, repayReq.getBank())) {
            repayAmount = repayTrialCustomFactory.execute(orderNo, repayReq.getBank());
        }
        // 非提前结清根据还款计划统计
        else {
            if (canCalRepayAmount(stagePlans, orderNo, repayReq.getBank())) {
                repayAmount = stagePlans.stream()
                        .map(stagePlan -> new BigDecimal(stagePlan.getPrincipal())
                                .add(new BigDecimal(stagePlan.getInterest()))
                                .add(stagePlan.getDamageFee() == null ? BigDecimal.ZERO : new BigDecimal(stagePlan.getDamageFee())))
                        .reduce(BigDecimal::add)
                        .orElseThrow(() -> new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, "分账金额计算异常"))
                        .intValue();
            } else {
                throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, "暂时无法执行还款");
            }
        }
        return Lists.newArrayList(repayAmount);
    }

    /**
     * 是否可执行还款
     *
     * @param stagePlans
     * @param orderNo
     * @return
     */
    private boolean canCalRepayAmount(List<StagePlan> stagePlans, String orderNo, String bank) {
        log.info("canCalRepayAmount入参stagePlans=[{}] orderNo=[{}] bank=[{}]", JSON.toJSONString(stagePlans), orderNo, bank);
        if (BankEnum.BQDBANK.name().equals(bank) || BankEnum.YILLION.name().equals(bank) || BankEnum.YLYXBANK.name().equals(bank) ) {
            return true;
        }
        // 最早还款日
        Date firstRepayDate = stagePlans.stream().min(Comparator.comparing(StagePlan::getRepayDate)).map(StagePlan::getRepayDate).get();
        // 当前日期晚于最早还款日（还款计划均未逾期）
        if (DateTime.now().withTimeAtStartOfDay().isAfter(new DateTime(firstRepayDate))) {
            BatchJobStatusKey key = new BatchJobStatusKey(new DateTime().withTimeAtStartOfDay()
                    .minusDays(1).toDate(), PLAN_BATCH_JOB_TYPE, bank);
            BatchJobStatus batchJobStatus = batchJobStatusService.selectByPrimaryKey(key);
            if (batchJobStatus == null || !"DONE".equals(batchJobStatus.getStatus())) {
                log.warn("还款计划未同步，暂时无法执行还款");
                return false;
            }
        }
        return true;
    }

}

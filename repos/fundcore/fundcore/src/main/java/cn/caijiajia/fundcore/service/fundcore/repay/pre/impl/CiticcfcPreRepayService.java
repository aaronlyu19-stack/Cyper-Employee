package cn.caijiajia.fundcore.service.fundcore.repay.pre.impl;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.fundcore.service.gateway.fundgw.AssetInfoThreadLocal;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

/**
 * 中信消金资方判断
 *
 * @Author wangjingyuan
 * @Date 2020/8/28 10:25 上午
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.CITICCFC)
public class CiticcfcPreRepayService extends CommonPreRepayService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private CommonRepayTrialService commonRepayTrialService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public PreRepayResp preRepayHandle(PreRepayReq req) {
        String orderNo = req.getStagePlans().get(0).getStageOrderNo();
        // 执行前置逻辑判断
        PreRepayResp preRepayResp = super.preRepayHandle(req);
        // 判断金额是否可覆盖资方费用
        Integer repayTotal = req.getRepayTotal();
        if (repayTotal < getRealRepayAmount(req)) {
            log.info("订单{}还款金额小于资方金额，切换为还呗扣款不分账", orderNo);
            preRepayResp.setChannel(RepayChannelEnum.PAYMENT);
        }
        return preRepayResp;
    }

    /**
     * 获取资方对客金额
     *
     * @param req
     * @return
     */
    private Integer getRealRepayAmount(PreRepayReq req) {
        // 查询所有还款计划
        String orderNo = req.getStagePlans().get(0).getStageOrderNo();
        List<Integer> stageNos = req.getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(orderNo, stageNos);
        if (stagePlanService.settleAdvance(stagePlans, req.getBank())) {
            return getSettleAmount(req, stagePlans.get(0).getLoanReceiptNo());
        }

        List<RepayReq.StagePlanBo> stagePlanBos = req.getStagePlans();
        stagePlanBos.sort(Comparator.comparingInt(RepayReq.StagePlanBo::getStage));
        List<Integer> stages = Lists.newArrayList(Collections2.transform(stagePlanBos, stagePlanBo -> stagePlanBo.getStage()));
        List<StagePlan> stagePlanAll = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        return stagePlanAll.stream()
                .filter(planInfo -> stages.contains(planInfo.getStageNo()))
                .map(stagePlan -> stagePlan.getTotalAmount() + Optional.ofNullable(stagePlan.getDamageFee()).orElse(0))
                .reduce(Math::addExact)
                .orElseThrow(() -> new CjjClientException(ErrorResponse.REPAY_ERR_CODE, "还款金额计算失败"));
    }

    /**
     * 提前结清金额
     *
     * @param req
     * @param loanReceiptNo
     * @return
     */
    private Integer getSettleAmount(PreRepayReq req, String loanReceiptNo) {
        // 查询所有还款计划
        String orderNo = req.getStagePlans().get(0).getStageOrderNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        try {
            AssetInfoThreadLocal.setAssetIdThreadLocal(order.getAssetId());
            RepayTransBo repayTransBo = RepayTransBo.builder()
                    .loanNo(loanReceiptNo)
                    .bank(req.getBank())
                    .build();
            RepayTrialResp repayTrialResp = commonRepayTrialService.repayTrialV2(repayTransBo);
            BigDecimal trialAmount = repayTrialResp.getTrialAmount();
            return trialAmount.intValue();
        } finally {
            AssetInfoThreadLocal.clearAssetIdThreadLocal();
        }
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.CITICCFC;
    }
}

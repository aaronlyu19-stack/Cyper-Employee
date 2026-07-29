package cn.caijiajia.fundcore.service.fundcore.repay.pre.impl;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

/**
 * 亿联资方判断
 *
 * @Author wangjingyuan
 * @Date 2020/8/28 10:25 上午
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.QINNOBANK,supportBanks = {BankEnum.XISHANG})
public class YillionPreRepayService extends CommonPreRepayService {

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public PreRepayResp preRepayHandle(PreRepayReq req) {
        // 执行前置逻辑判断
        PreRepayResp preRepayResp = super.preRepayHandle(req);
        // 判断金额是否可覆盖资方费用
        Integer repayTotal = req.getRepayTotal();
        // 查询所有还款计划
        String orderNo = req.getStagePlans().get(0).getStageOrderNo();
        List<Integer> stageNos = req.getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(orderNo, stageNos);
        if (stagePlanService.settleAdvance(stagePlans, req.getBank())) {
            return preRepayResp;
        }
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
        List<RepayReq.StagePlanBo> stagePlanBos = req.getStagePlans();
        stagePlanBos.sort(Comparator.comparingInt(RepayReq.StagePlanBo::getStage));
        List<Integer> stages = Lists.newArrayList(Collections2.transform(stagePlanBos, stagePlanBo -> stagePlanBo.getStage()));
        String orderNo = req.getStagePlans().get(0).getStageOrderNo();
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        return stagePlans.stream()
                .filter(planInfo -> stages.contains(planInfo.getStageNo()))
                .map(stagePlan -> stagePlan.getTotalAmount() + Optional.ofNullable(stagePlan.getDamageFee()).orElse(0))
                .reduce(Math::addExact)
                .orElseThrow(() -> new CjjClientException(ErrorResponse.REPAY_ERR_CODE, "还款金额计算失败"));
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.QINNOBANK;
    }
}

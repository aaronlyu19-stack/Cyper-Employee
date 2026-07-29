package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICommonRepayCheckServiceV2;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 检查是否支持还款日做结清，默认支持，不支持的需要做配置哦, 每一期的还款日都不可以结清
 * Created by huangshimin on 2019-07-25.
 */
@Service
public class CheckDueSettleCommonService implements ICommonRepayCheckServiceV2 {

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public void checkRepay(String bank,List<String> checkItems, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {
        //获取每期还款计划
        List<StagePlan> planList = stagePlanService.getStagePlanByStageOrderNo(stagePlans.get(0).getStageOrderNo());
        if ((checkItems == null || checkItems.contains(RepayCheckEnum.DUE_SETTLE.toString())) && stagePlanService.isDueRepay(planList) && plans.size() > 1) {
            // 阳光消金，如果在还款日发起结清，抛固定的异常
            if (BankEnum.YGXJCFC.name().equals(bank)) {
                throw new CjjClientException(ErrorResponse.SETTLE_ADVANCE_CODE, "因合作方限制，该笔订单暂无法提前结清，请先还当期后再于次日下午结清");
            }
            throw CommonExceptionFactory.dueSettleException;
        }
    }
}

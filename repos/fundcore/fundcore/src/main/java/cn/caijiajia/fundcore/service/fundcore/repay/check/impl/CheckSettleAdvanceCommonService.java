package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICommonRepayCheckServiceV2;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 是否支持提前结清
 * <p>
 * Created by zhanghao on 2019/6/13.
 * 说明：检查是否提前结清， 如果在配置fundcore_pre_repay_check_config中对应资方加入了SETTLE_ADVANCE，
 * 在用户发生提前结清，会进行校验，并将结果保存在参数传入的resultMap中，如果没有配置，则在提前结清时，抛出异常。
 */

@Slf4j
@Service
public class CheckSettleAdvanceCommonService implements ICommonRepayCheckServiceV2 {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private CommonService commonService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CommonConfigs commonConfigs;

    private static final int DAY_28 = 28;
    private static final int DAY_27 = 27;

    @Override
    public void checkRepay(String bank, List<String> checkItems, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {
        // 阳关消金特殊提前结清场景限制
        // 判断当订单在28日结清，但客户账还款日在28号之后（29，30，31），弹窗提示用户：因合作方限制，该笔订单暂无法提前结清，请先还当期后再于次日下午结清
        // 判断当订单在客户账还款日结清（29，30，31日），但资方还款日为28日，弹窗提示用户：因合作方限制，该笔订单暂无法提前结清，请先还当期后再于次日下午结清
        List<Integer> stageNoList = plans.stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());

        if (BankEnum.YGXJCFC.name().equals(bank) && stagePlans.size() > 1
                && stagePlans.get(0).getTotalStage().equals(Collections.max(stageNoList))
                && new DateTime().getDayOfMonth() > DAY_27
                && stagePlans.stream().anyMatch(localPlan -> new DateTime(localPlan.getRepayDate()).getDayOfMonth() == DAY_28)) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(plans.get(0).getStageOrderNo());
            StageOrdersResp loanOrdersInfo = commonService.getLoanOrdersInfo(order.getUid(), order.getStageOrderNo());
            List<OrdersInfo.PlanInfo> loanPlanList = loanOrdersInfo.getOrdersInfoList().get(0).getPlanInfoList().stream().filter(loanPlan -> stageNoList.contains(loanPlan.getStageNo())).collect(Collectors.toList());
            // 资金的还款日是28，对客是29之后，当前时间是28号之后
            if (new DateTime().getDayOfMonth() == DAY_28
                    || loanPlanList.stream().anyMatch(loanPlan -> new DateTime(loanPlan.getRepaymentDate()).getDayOfMonth() > DAY_28)) {
                throw new CjjClientException(ErrorResponse.SETTLE_ADVANCE_CODE, "因合作方限制，该笔订单暂无法提前结清，请先还当期后再于次日下午结清");
            }
        }
        if (!resultMap.containsKey(RepayCheckEnum.OVERDUE.toString()) && stagePlanService.settleAdvance(stagePlans, bank)) {
            if (checkItems == null || !checkItems.contains(RepayCheckEnum.SETTLE_ADVANCE.toString())) {
                log.warn("stageOrderNo:{},还款参数:{}, 不能提前结清", stagePlans.get(0).getStageOrderNo(), JSONObject.toJSONString(plans));
                throw CommonExceptionFactory.settleAdvanceRepayException;
            }
            if(commonConfigs.getRepayMinStageNo().containsKey(bank) && commonConfigs.getRepayMinStageNo().get(bank)!= null){
                if(stagePlans.get(0).getStageNo()<commonConfigs.getRepayMinStageNo().get(bank)){
                    log.warn("stageOrderNo:{},还款参数:{}, 未达到指定期数，不能提前结清", stagePlans.get(0).getStageOrderNo(), JSONObject.toJSONString(plans));
                    throw CommonExceptionFactory.settleAdvanceRepayException;
                }
            }
            int nowHour = DateUtils.getHour(new Date());
            if (BankEnum.ZBANK.name().equals(bank) && (nowHour >= 22 || nowHour <= 2)) {
                log.warn("stageOrderNo:{},还款参数:{}，众邦在22点到2点直接不支持提前结清", stagePlans.get(0).getStageOrderNo(), JSONObject.toJSONString(plans));
                throw CommonExceptionFactory.settleAdvanceRepayException;
            }
            resultMap.putIfAbsent(RepayCheckEnum.SETTLE_ADVANCE.toString(), 1);
        }
    }

}

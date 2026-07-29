package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICommonRepayCheckServiceV2;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.joda.time.DateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 检查放款日是否支持还款
 */

@Slf4j
@Service
public class CheckRepayOnLoanDateService implements ICommonRepayCheckServiceV2 {

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public void checkRepay(String bank, List<String> checkItems, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {
        Date currentDate = DateUtils.getStartTimeOfDay(new Date());
        Date valueDate = stagePlans.get(0).getCreatedAt();
        try {
            StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(stagePlans.get(0).getStageOrderNo());
            LendProcessParam lendProcessParam = JSONObject.parseObject(order.getRespInfo(), LendProcessParam.class);
            QuotaHandleResult lendResult = lendProcessParam.getLendResult();
            if (lendResult != null && Objects.nonNull(lendResult.getBillingDate())) {
                valueDate = lendResult.getBillingDate();
            }
        } catch (Exception e) {
            log.info("起息日取值失败");
        }
        if ((checkItems == null ||
                !checkItems.contains(RepayCheckEnum.REPAY_ON_LOAN_DATE.toString()))
                && DateTimeComparator.getInstance().compare(currentDate, valueDate) <= 0) {
            log.warn("bank={},stageOrderNo:{},还款参数:{}, 不支持放款日还款", bank, stagePlans.get(0).getStageOrderNo(), JSONObject.toJSONString(plans));
            throw CommonExceptionFactory.repayInPayDayException;
        }
    }
}

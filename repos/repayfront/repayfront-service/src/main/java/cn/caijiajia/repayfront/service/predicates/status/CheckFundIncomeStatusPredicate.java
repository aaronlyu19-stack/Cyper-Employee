package cn.caijiajia.repayfront.service.predicates.status;

import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.configuration.dto.NotSupportRepayMsg;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.service.impl.RepayCommonService;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 当前借款订单有分期仍在还款中，资方未入账成功，再次提交还款
 *
 * @author baizhaojun
 * @version 1.0.0
 * @since 2021/1/26
 */
@Slf4j
@Component
public class CheckFundIncomeStatusPredicate implements Predicate<RepayOrderBo> {

    @Autowired
    private RepayCommonService repayCommonService;

    private static final Logger LOGGER = Logger.of(log);

    @Override
    public boolean apply(@Nullable RepayOrderBo repayOrderBo) {
        if (repayOrderBo == null) {
            return true;
        }
        RepayRuleBo repayRuleBo = repayOrderBo.getRepayRule();
        if (repayRuleBo == null) {
            return true;
        }
        if (BooleanUtils.isTrue(repayRuleBo.getStageInPayment())) {
            checkForDockingIncomeSuccess(repayOrderBo, repayRuleBo);
        }
        return true;
    }


    /**
     * 检查资方是否入账成功
     *
     * @param repayOrderBo
     * @param repayRuleBo
     */
    private void checkForDockingIncomeSuccess(RepayOrderBo repayOrderBo, RepayRuleBo repayRuleBo) {
        if (repayOrderBo.getExistFundPayingStagePlan()) {
            return;
        }
        LogPayLoad logPayLoad = LogPayLoad.of(String.format("当前借款订单有分期扔在还款中，资方未入账成功，再次提交还款，dockingIncomeSuccess:%s，blockRepayBeforeDockingIncomeSuccess:%s", false, repayRuleBo.getBlockRepayBeforeDockingIncomeSuccess()), repayRuleBo);
        LOGGER.info(logPayLoad);
        int code = ErrorResponseConstants.REPAY_BEFORE_DOCKING_INCOME_SUCCESS_NOT_SUPPORT.getCode();
        String defaultMsg = ErrorResponseConstants.REPAY_BEFORE_DOCKING_INCOME_SUCCESS_NOT_SUPPORT.getMsg();
        String msg = repayCommonService.getNoCanRepayMsg(NotSupportRepayMsg::getPrecedePlanNotAllPayOffMsg,
                repayOrderBo.getAssetBank(),
                repayOrderBo.getAssetId(), defaultMsg);
        throw new RepayFrontBizException(code, msg, JSON.toJSONString(repayOrderBo));
    }

}

package cn.caijiajia.repayfront.service.predicates.check;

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
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 订单入账状态校验器
 * <p>
 * 该类用于校验还款订单的资方入账状态。当配置要求在资方入账成功前阻止还款时，
 * 会检查订单中是否存在还款中但资方尚未入账成功的分期计划，如存在则阻止本次还款。
 * </p>
 *
 * @author liMingLiang
 * @date 2020/6/15
 */
@Slf4j
@Component
public class CheckStageOrderIncomePredicate implements Predicate<List<RepayOrderBo>> {

    @Autowired
    private RepayCommonService repayCommonService;

    private static final Logger LOGGER = Logger.of(log);


    /**
     * 执行订单入账状态校验
     * <p>
     * 遍历所有还款订单，检查是否配置了"资方入账成功前阻止还款"规则。
     * 如果配置了该规则，则调用checkForDockingIncomeSuccess方法进行详细校验。
     * </p>
     *
     * @param orderBoList 还款订单业务对象列表
     * @return true 校验通过
     * @throws RepayFrontBizException 当存在还款中但资方未入账的分期计划时抛出异常
     */
    @Override
    public boolean apply(@Nullable List<RepayOrderBo> orderBoList) {
        if (CollectionUtils.isEmpty(orderBoList)) {
            return true;
        }
        for (RepayOrderBo repayOrderBo : orderBoList) {
            RepayRuleBo repayRuleBo = repayOrderBo.getRepayRule();
            if (repayRuleBo == null) {
                continue;
            }
            if (BooleanUtils.isNotTrue(repayRuleBo.getBlockRepayBeforeDockingIncomeSuccess())) {
                continue;
            }
            checkForDockingIncomeSuccess(repayOrderBo, repayRuleBo);
        }
        return true;
    }

    /**
     * 检查资方入账成功状态
     * <p>
     * 校验当前订单中是否存在还款中但资方尚未入账成功的分期计划。
     * 如果存在这样的分期计划，则抛出业务异常阻止本次还款。
     * </p>
     *
     * @param repayOrderBo 还款订单业务对象
     * @param repayRuleBo  还款规则业务对象
     * @throws RepayFrontBizException 当存在还款中但资方未入账的分期计划时抛出异常
     */
    private void checkForDockingIncomeSuccess(RepayOrderBo repayOrderBo, RepayRuleBo repayRuleBo) {
        if (repayOrderBo.getExistFundPayingStagePlan()) {
            return;
        }
        LogPayLoad logPayLoad = LogPayLoad.of(String.format("当前借款订单有分期扔在还款中，资方未入账成功，再次提交还款，dockingIncomeSuccess:%s，blockRepayBeforeDockingIncomeSuccess:%s", false, repayRuleBo.getBlockRepayBeforeDockingIncomeSuccess()), repayOrderBo);
        LOGGER.debug(logPayLoad);
        int code = ErrorResponseConstants.REPAY_BEFORE_DOCKING_INCOME_SUCCESS_NOT_SUPPORT.getCode();
        String defaultMsg = ErrorResponseConstants.REPAY_BEFORE_DOCKING_INCOME_SUCCESS_NOT_SUPPORT.getMsg();
        String msg = repayCommonService.getNoCanRepayMsg(NotSupportRepayMsg::getPrecedePlanNotAllPayOffMsg,
                repayOrderBo.getAssetBank(),
                repayOrderBo.getAssetId(), defaultMsg);
        throw new RepayFrontBizException(code, msg, JSON.toJSONString(repayOrderBo));
    }

}

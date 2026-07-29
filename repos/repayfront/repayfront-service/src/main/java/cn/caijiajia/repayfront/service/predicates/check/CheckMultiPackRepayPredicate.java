package cn.caijiajia.repayfront.service.predicates.check;

import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * 检查是否支持跨订单的多期打包还款
 *
 * @author baizhaojun
 */
@Slf4j
@Component
public class CheckMultiPackRepayPredicate implements Predicate<List<RepayOrderBo>> {

    @Override
    public boolean apply(@Nullable List<RepayOrderBo> repayOrderBos) {
        //标准随借随还订单不支持与其他订单（随借随还或者非随借随还）一起还款
        Map<String, List<RepayOrderBo>> repayOrderBoMap = repayOrderBos.stream()
                .filter(repayOrderBoItem -> StringUtils.isNotEmpty(repayOrderBoItem.getFreeRepay()))
                .collect(Collectors.groupingBy(RepayOrderBo::getFreeRepay));

        if (repayOrderBoMap.keySet().contains(Constants.STRING_Y) && (repayOrderBoMap.get(Constants.STRING_Y).size() > 1 || repayOrderBoMap.keySet().size() > 1)) {
            throw new RepayFrontBizException(ErrorResponseConstants.MULTIPLE_ORDERS_WITH_FREE_REPAY_NOT_SUPPORT);
        }
        Set<String> stageOrderNo = repayOrderBos.stream().map(RepayOrderBo::getOrderNo).collect(Collectors.toSet());
        //任一资方不支持多订单还款，则配置生效
        boolean multipleOrdersPartRepay = repayOrderBos.stream().map(RepayOrderBo::getRepayRule).filter(Objects::nonNull).map(RepayRuleBo::isMultipleOrdersPartRepay).anyMatch(BooleanUtils::isTrue);
        if (stageOrderNo.size() > 1 && multipleOrdersPartRepay) {
            throw new RepayFrontBizException(ErrorResponseConstants.MULTIPLE_ORDERS_PART_REPAY_NOT_SUPPORT);
        }
        return true;
    }

}

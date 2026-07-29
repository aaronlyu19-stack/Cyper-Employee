package cn.caijiajia.repayfront.service.predicates.status;

import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.sunline.cls.param.enums.TermStatus;
import com.google.common.base.Predicate;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @desc: 是否展示部分还款入口校验规则
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/6/21 08:38
 **/
@Slf4j
@Component
public class ShowPartRepayTag4BillPredicate implements Predicate<List<RepayOrderBo>> {
    @Override
    public boolean apply(@Nullable List<RepayOrderBo> repayOrderList) {
        // 根据分期状态对 AssetKey 进行分组，目的都是为大幅减少账期制分期的计算量
        Map<String, Set<String>> assetKeySetMapByStatus = Maps.newConcurrentMap();
        Map<String, Optional<RepayRuleBo>> repayRuleMapByAssetKey = Maps.newConcurrentMap();

        repayOrderList.stream()
                .map(RepayOrderBo::getRepayPlanBoList)
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(StagePlanBo::getStatus))
                .forEach((k, v) -> {
                    assetKeySetMapByStatus.put(k, v.stream().map(StagePlanBo::getAssetKey).collect(Collectors.toSet()));
                });

        // 根据AssetKey对校验状态进行分组
        repayOrderList.stream()
                .collect(Collectors.groupingBy(RepayOrderBo::getAssetKey))
                .forEach((k, v) -> repayRuleMapByAssetKey.put(k, v.stream().map(RepayOrderBo::getRepayRule).findAny()));

        // 计算每个资金包的支持情况
        Set<Boolean> showAppPartRepayTagSet = Sets.newHashSet();
        // 计算没有逾期和已经逾期的资金包"部分还款"支持情况，之后所有配置均为支持，最终整体结果才可以支持
        assetKeySetMapByStatus.forEach((status, assetKeySet) -> {
            //没有逾期且未结清的资金包
            if (!TermStatus.valueOf(status).isEnd() && !TermStatus.valueOf(status).isOverDue()) {
                assetKeySet.forEach(assetKey -> {
                    //默认不支持，已经有标记值，则对已经标记的值和现计算值取交集
                    Optional<RepayRuleBo> repayRuleBoOpt = repayRuleMapByAssetKey.get(assetKey);
                    repayRuleBoOpt.ifPresent(repayRuleBo -> {
                        showAppPartRepayTagSet.add(BooleanUtils.isFalse(repayRuleBo.getAppBeforePartRepayExceed()));
                    });
                });
            }
            //逾期资金包
            if (!TermStatus.valueOf(status).isEnd() && TermStatus.valueOf(status).isOverDue()) {
                assetKeySet.forEach(assetKey -> {
                    //默认不支持，已经有标记值，则对已经标记的值和现计算值取交集
                    Optional<RepayRuleBo> repayRuleBoOpt = repayRuleMapByAssetKey.get(assetKey);
                    repayRuleBoOpt.ifPresent(repayRuleBo -> {
                        showAppPartRepayTagSet.add(BooleanUtils.isFalse(repayRuleBo.getAppAfterPartRepayExceedBeforeDebtTransfer()));
                    });
                });
            }


        });
        repayOrderList.forEach(repayOrderBo -> {
            repayOrderBo.setShowAppPartRepayTag(showAppPartRepayTagSet.stream().allMatch(BooleanUtils::isTrue));
        });
        return true;
    }

}

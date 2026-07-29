package cn.caijiajia.hbloandeal.service.costdetail;

import cn.caijiajia.lendengine.common.bo.RoutableFundBo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 息费明细资方解析器（REQ-34839）
 * <p>
 * 职责：基于 lendengine 返回的大列表（含 assetId + assetBank），按资方去重后截取外露资方。
 * <p>
 * 注：大列表由 lendengine 计算并返回，hbloandeal 侧只做去重 + 截取。
 */
@Slf4j
@Service
public class CostDetailLenderResolver {

    /**
     * 从大列表中解析外露资方（按 assetBank 去重后截取前 N 个）
     * <p>
     * 大列表已由 lendengine 按路由优先级排序，且已排除 ZYB。
     *
     * @param bigList     lendengine 返回的大列表（含 assetId + assetBank）
     * @param lenderCount 外露展示资方数量
     * @return 外露资方列表（按路由优先级排序，已按 bank 去重）
     */
    public List<RoutableFundBo> resolveExposedLenders(List<RoutableFundBo> routableFundList, int lenderCount) {
        if (CollectionUtils.isEmpty(routableFundList)) {
            return Collections.emptyList();
        }
        // 按 bankCode 去重（保序，保留首次出现的 assetId），取前 lenderCount 个
        return routableFundList.stream()
                .filter(bo -> bo.getBankCode() != null)
                .collect(Collectors.toMap(
                        RoutableFundBo::getBankCode,
                        Function.identity(),
                        (existing, replacement) -> existing,
                        LinkedHashMap::new))
                .values().stream()
                .limit(lenderCount > 0 ? lenderCount : Long.MAX_VALUE)
                .collect(Collectors.toList());
    }
}

package cn.caijiajia.lendengine.service.lend.v3;

import cn.caijiajia.lendengine.configuration.Configs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 暂无头寸资金列表（即「列表2」）计算服务（REQ-34839 息费明细改造）。
 *
 * <p>数据源为月度排期资金包：由 fundconfig 推送到配置中心，本服务通过 {@link Configs} 本地读取（零运行时 RPC），
 * 计算暂无头寸资金列表 = 月度排期资金包 − 头寸通过资金包。
 *
 * <p>降级语义：配置缺失 / 配置为空 时均返回空列表，暂无头寸资金列表视为空，
 * 支持路由的资金列表（大列表）退化为「可排序资金列表 − {ZYB}」，不阻断主借款链路。
 *
 * @author 付晓飞
 * @date 2026-05-28
 */
@Service
@Slf4j
public class NoPositionFundListService {

    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

    @Autowired
    private Configs configs;

    /**
     * 计算暂无头寸资金列表（列表2 = 月度排期资金包 − 头寸通过资金包）。
     *
     * @param applyTime               进件时间，用于确定所属月份；为空则取当前时间
     * @param headcountPassedAssetIds 头寸通过资金包 assetId 集合
     * @return 暂无头寸资金列表的 assetId 列表；无月度排期数据时返回空列表
     */
    public List<String> calcNoPositionFundList(Date applyTime, Collection<String> headcountPassedAssetIds) {
        List<String> monthlyAssets = getMonthlyScheduleAssets(monthOf(applyTime));
        if (CollectionUtils.isEmpty(monthlyAssets)) {
            return Collections.emptyList();
        }
        Set<String> passed = CollectionUtils.isEmpty(headcountPassedAssetIds)
                ? Collections.emptySet() : new HashSet<>(headcountPassedAssetIds);
        return monthlyAssets.stream()
                .distinct()
                .filter(assetId -> !passed.contains(assetId))
                .collect(Collectors.toList());
    }

    /**
     * 读取指定月份的月度排期资金包 assetId 列表（本地配置，无 RPC），作为暂无头寸资金列表的数据源。
     *
     * @param month 月份，格式 yyyy-MM
     * @return assetId 列表；配置缺失返回空列表
     */
    public List<String> getMonthlyScheduleAssets(String month) {
        Map<String, List<String>> config = configs.getMonthlyScheduleAssets();
        if (config == null || month == null) {
            return Collections.emptyList();
        }
        List<String> assets = config.get(month);
        return assets == null ? Collections.emptyList() : assets;
    }

    /**
     * 计算进件所属月份（自然月，yyyy-MM）。
     */
    String monthOf(Date applyTime) {
        Date date = applyTime == null ? new Date() : applyTime;
        return YearMonth.from(date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()).format(MONTH_FORMATTER);
    }
}

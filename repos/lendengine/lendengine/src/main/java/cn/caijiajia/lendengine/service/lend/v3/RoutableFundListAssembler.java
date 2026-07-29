package cn.caijiajia.lendengine.service.lend.v3;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.PartnerBasicConfigModule;
import cn.caijiajia.lendengine.common.bo.RoutableFundBo;
import cn.caijiajia.lendengine.common.constant.FundGuaranteeModel;
import cn.caijiajia.lendengine.common.constant.FundLendModeEnum;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 支持路由的资金列表装配器（即「大列表」装配器，REQ-34839 息费明细改造）。
 *
 * <p>合成规则（与研发确认）：
 * <ol>
 *   <li>支持路由的资金列表 = (可排序资金列表 ∪ 暂无头寸资金列表) − {ZYB}；</li>
 *   <li>按 assetId 去重（保留首次出现）；</li>
 *   <li>当前路出资金包置于列表首位；</li>
 *   <li>每个元素标记 inSortableFundList（是否在可排序资金列表中）+ bankCode/lendInstitution + priority（首位为 0）。</li>
 * </ol>
 *
 * <p>可排序资金列表顺序直接取策略输出（processHitList），不二次重排。ZYB 复用借款路由已有标识
 * （{@code Configs.routeDefaultAssetId}，形如 {@code "ZYB-ZYB"}，取 bank 段）。
 *
 * @author 付晓飞
 * @date 2026-06-03
 */
@Slf4j
@Component
public class RoutableFundListAssembler {

    private static final String ZYB_BANK_ASSET_SEPARATOR = "-";

    @Autowired
    private FundConfigService fundConfigService;

    /**
     * 合成支持路由的资金列表（大列表）。
     *
     * @param sortableFundList      可排序资金列表（列表1，排序命中、可放款的 assetId，有序，来源 FundInfoV3.sortableFundAssetIds）
     * @param noPositionFundList    暂无头寸资金列表（列表2，月度排期 − 头寸通过，差集）
     * @param currentAssetId        当前路出资金包 assetId（置于列表首位），可为空
     * @param assetIdWithBankDict   assetId → 资方编码 映射（用于解析 bankCode 及识别 ZYB）
     * @param routeDefaultAssetId   ZYB 标识（形如 "ZYB-ZYB"），用于剔除 ZYB；为空则不剔除
     * @return 支持路由的资金列表；输入全空时返回空列表
     */
    public List<RoutableFundBo> assemble(List<String> sortableFundList,
                                         List<String> noPositionFundList,
                                         String currentAssetId,
                                         Map<String, String> assetIdWithBankDict,
                                         String routeDefaultAssetId) {
        // 1. 并集 + 去重：当前资金包置首，其后可排序资金列表、暂无头寸资金列表（均保留各自顺序）
        Set<String> ordered = new LinkedHashSet<>();
        if (StringUtils.hasText(currentAssetId)) {
            ordered.add(currentAssetId);
        }
        addAll(ordered, sortableFundList);
        addAll(ordered, noPositionFundList);

        // 2. 计算可排序资金列表集合（用于 inSortableFundList 标记）与 ZYB 资方编码
        Set<String> sortableFundSet = CollectionUtils.isEmpty(sortableFundList) ? new HashSet<>() : new HashSet<>(sortableFundList);
        String zybBankCode = parseZybBankCode(routeDefaultAssetId);

        // 3. 逐项装配，剔除 ZYB
        List<RoutableFundBo> result = new ArrayList<>(ordered.size());
        int priority = 0;
        for (String assetId : ordered) {
            String bankCode = resolveBankCode(assetId, assetIdWithBankDict);
            if (isZyb(assetId, bankCode, zybBankCode)) {
                continue;
            }
            String fundLendMode = resolveFundLendMode(bankCode, assetId);
            result.add(RoutableFundBo.builder()
                    .assetId(assetId)
                    .bankCode(bankCode)
                    .inSortableFundList(sortableFundSet.contains(assetId))
                    .priority(priority++)
                    .feeRate(resolveFeeRate(bankCode, assetId))
                    .fundLendMode(fundLendMode)
                    .fundGuaranteeMode(resolveFundGuaranteeMode(bankCode, assetId, fundLendMode))
                    .build());
        }
        return result;
    }

    private void addAll(Set<String> target, List<String> source) {
        if (CollectionUtils.isEmpty(source)) {
            return;
        }
        for (String assetId : source) {
            if (StringUtils.hasText(assetId)) {
                target.add(assetId);
            }
        }
    }

    /**
     * 从 routeDefaultAssetId（形如 "ZYB-ZYB"，bank-assetId）解析 ZYB 资方编码。
     */
    private String parseZybBankCode(String routeDefaultAssetId) {
        if (!StringUtils.hasText(routeDefaultAssetId)) {
            return null;
        }
        int idx = routeDefaultAssetId.indexOf(ZYB_BANK_ASSET_SEPARATOR);
        return idx > 0 ? routeDefaultAssetId.substring(0, idx) : routeDefaultAssetId;
    }

    private String resolveBankCode(String assetId, Map<String, String> assetIdWithBankDict) {
        if (assetId != null && assetId.contains(ZYB_BANK_ASSET_SEPARATOR)) {
            return assetId.substring(0, assetId.indexOf(ZYB_BANK_ASSET_SEPARATOR));
        }
        return assetIdWithBankDict == null ? null : assetIdWithBankDict.get(assetId);
    }

    /**
     * 是否为 ZYB：资方编码命中 ZYB，或 assetId 本身等于 ZYB 标识。
     */
    private boolean isZyb(String assetId, String bankCode, String zybBankCode) {
        if (!StringUtils.hasText(zybBankCode)) {
            return false;
        }
        return zybBankCode.equals(bankCode) || zybBankCode.equals(assetId);
    }

    /**
     * 取资金包对应的资方利率（资金配置中心放款配置 rate 字段）。
     *
     * <p>bankCode/assetId 缺失、配置或基础配置区为空时返回 null（取数失败由 {@link FundConfigService} 内部降级为 null）。
     */
    private BigDecimal resolveFeeRate(String bankCode, String assetId) {
        if (fundConfigService == null || !StringUtils.hasText(bankCode) || !StringUtils.hasText(assetId)) {
            return null;
        }
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(bankCode, assetId);
        if (lendConfig == null || lendConfig.getFundBasicConfigModule() == null) {
            return null;
        }
        return lendConfig.getFundBasicConfigModule().getRate();
    }

    /**
     * 取资金包对应的资方放款模式（fundLendMode），既直接输出到 {@link RoutableFundBo#getFundLendMode()}，
     * 也用于推导担保模式时判定联合担保（UNION）。
     *
     * <p>取资金配置中心默认断直连放款模式（{@code buildDefaultFundLendMode}，内部走 BasicConfig 本地缓存并自带异常兜底）；
     * bankCode/assetId 缺失时返回 null。
     */
    private String resolveFundLendMode(String bankCode, String assetId) {
        if (fundConfigService == null || !StringUtils.hasText(bankCode) || !StringUtils.hasText(assetId)) {
            return null;
        }
        return fundConfigService.buildDefaultFundLendMode(bankCode, assetId);
    }

    /**
     * 取资金包对应的资方担保模式（口径对齐 {@code AssemblyV3Service#buildFundGuaranteeMode}）。
     *
     * <ol>
     *   <li>fundLendMode 为断直连联保（{@link FundLendModeEnum#CUT_LINE_MODE_UNION}）→ UNION（联合担保）；</li>
     *   <li>否则按该包资方担保开关推出：guarantee=true → INDEPENDENT（独立担保），否则 UNSECURED（无担保）。</li>
     * </ol>
     *
     * <p>bankCode/assetId 缺失返回 null；取数或解析异常降级为 null（不阻断列表合成）。
     */
    private String resolveFundGuaranteeMode(String bankCode, String assetId, String fundLendMode) {
        if (fundConfigService == null || !StringUtils.hasText(bankCode) || !StringUtils.hasText(assetId)) {
            return null;
        }
        try {
            // 1：上游传断直连联保 → 联合担保
            if (FundLendModeEnum.CUT_LINE_MODE_UNION.name().equals(fundLendMode)) {
                return FundGuaranteeModel.UNION.name();
            }
            // 2：断直连/不传 → 担保开关打开为独立担保，否则无担保
            PartnerBasicConfigModule partnerBasicConfigModule =
                    fundConfigService.getBasicConfig(bankCode, assetId).getPartnerBasicConfigModule();
            return Boolean.TRUE.equals(partnerBasicConfigModule.getGuarantee())
                    ? FundGuaranteeModel.INDEPENDENT.name()
                    : FundGuaranteeModel.UNSECURED.name();
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("构建资方担保模式异常", bankCode + "-" + assetId, fundLendMode));
            return null;
        }
    }
}

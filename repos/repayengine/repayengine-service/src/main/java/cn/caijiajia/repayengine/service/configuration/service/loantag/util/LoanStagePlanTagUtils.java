package cn.caijiajia.repayengine.service.configuration.service.loantag.util;

import cn.caijiajia.repayengine.service.configuration.service.loantag.dto.LoanStagePlanTagConfig;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Sets;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/5/29
 */
public class LoanStagePlanTagUtils {

    private LoanStagePlanTagUtils() {
    }

    public static Optional<LoanStagePlanTagConfig.Export> doCalcExport(LoanStagePlanTagConfig config, Set<String> tagSet, Set<String> assetBankSet) {
        if (tagSet == null) {
            tagSet = Sets.newHashSet();
        }
        if (assetBankSet == null) {
            assetBankSet = Sets.newHashSet();
        }

        if (config == null || CollectionUtils.isEmpty(config.getTagConfigList())) {
            return Optional.empty();
        }
        List<LoanStagePlanTagConfig.TagConfig> sortedTagConfigList = config.getTagConfigList().stream().sorted(Comparator.comparingInt(LoanStagePlanTagConfig.TagConfig::getSeq)).collect(Collectors.toList());
        for (LoanStagePlanTagConfig.TagConfig tagConfig : sortedTagConfigList) {
            LoanStagePlanTagConfig.Param param = tagConfig.fetchParam();
            boolean tagMatch = calcSetMatch(param.getTagSet(), tagSet);
            boolean bankMatch = calcSetMatch(param.getAssetBankSet(), assetBankSet);
            if (tagMatch && bankMatch) {
                return Optional.ofNullable(tagConfig.getExport());
            }
        }
        return Optional.empty();
    }

    /**
     * 输入的集合中，有一个匹配定义，则匹配成功
     *
     * @param definedSet 已定义的集合
     * @param inputSet   输入的集合
     * @return 输入的集合是否匹配定义
     */
    private static boolean calcSetMatch(Set<String> definedSet, Set<String> inputSet) {
        if (CollectionUtils.isEmpty(definedSet)) {
            return true;
        }
        if (CollectionUtils.isEmpty(inputSet)) {
            return false;
        }
        for (String value : inputSet) {
            if (definedSet.contains(value)) {
                return true;
            }
        }
        return false;
    }

}

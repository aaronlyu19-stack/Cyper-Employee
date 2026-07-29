package cn.caijiajia.repayengine.service.configuration.service.loantag.util;

import cn.caijiajia.repayengine.service.configuration.service.loantag.dto.LoanStagePlanTagConfig;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.junit.Assert;
import org.junit.Test;

import java.util.Optional;
import java.util.Set;

import static cn.caijiajia.repayengine.service.configuration.service.loantag.util.LoanStagePlanTagUtils.doCalcExport;

/**
 * @author liMingLiang
 * @date 2020/5/29
 */
public class LoanStagePlanTagUtilsTest {

    private final LoanStagePlanTagConfig config = new LoanStagePlanTagConfig();

    @Test
    public void calcExport() {
        checkExport(null, null, null, doCalcExport(config, Sets.newHashSet(), Sets.newHashSet()));

        config.setTagConfigList(Lists.newArrayList(new LoanStagePlanTagConfig.TagConfig()));
        checkExport(null, null, null, doCalcExport(config, Sets.newHashSet(), Sets.newHashSet()));

        config.setTagConfigList(Lists.newArrayList(
                buildTagConfig(null, Sets.newHashSet("a"), Sets.newHashSet("b"), "qwe", "adf")
        ));
        checkExport(null, null, null, doCalcExport(config, Sets.newHashSet("qqq", "aaa"), Sets.newHashSet("bbb", "ccc")));
        checkExport(null, null, null, doCalcExport(config, Sets.newHashSet("qqq", "a"), Sets.newHashSet("bbb", "ccc")));
        checkExport(null, null, null, doCalcExport(config, Sets.newHashSet("qqq", "aaa"), Sets.newHashSet("b", "ccc")));
        checkExport("qwe", "adf", true, doCalcExport(config, Sets.newHashSet("aaa", "qqq", "a"), Sets.newHashSet("b", "ccc")));

        config.setTagConfigList(Lists.newArrayList(
                buildTagConfig(1, Sets.newHashSet("a"), Sets.newHashSet("b"), "qwe", "adf"),
                buildTagConfig(2, Sets.newHashSet("a", "c"), Sets.newHashSet("b", "d"), "zxc", "vbn"),
                buildTagConfig(3, Sets.newHashSet("a", "c", "g"), Sets.newHashSet("b", "d", "f"), null, null)
        ));
        checkExport("qwe", "adf", true, doCalcExport(config, Sets.newHashSet("aaa", "qqq", "a"), Sets.newHashSet("b", "ccc")));
        checkExport("zxc", "vbn", false, doCalcExport(config, Sets.newHashSet("aaa", "qqq", "a"), Sets.newHashSet("d", "ccc")));
        checkExport("zxc", "vbn", false, doCalcExport(config, Sets.newHashSet("aaa", "qqq", "c"), Sets.newHashSet("d", "ccc")));
        checkExport(null, null, null, doCalcExport(config, Sets.newHashSet("aaa", "qqq", "c"), Sets.newHashSet("a", "ccc")));
        checkExport(null, null, true, doCalcExport(config, Sets.newHashSet("aaa", "qqq", "g"), Sets.newHashSet("f", "ccc")));
    }

    private LoanStagePlanTagConfig.TagConfig buildTagConfig(Integer seq, Set<String> tagSet, Set<String> assetBankSet, String bizCodeFlag, String splitAmountFlag) {
        LoanStagePlanTagConfig.TagConfig tagConfig = LoanStagePlanTagConfig.TagConfig.builder()
                .param(LoanStagePlanTagConfig.Param.builder()
                        .tagSet(tagSet)
                        .assetBankSet(assetBankSet)
                        .build())
                .export(LoanStagePlanTagConfig.Export.builder()
                        .bizCodeFlag(bizCodeFlag)
                        .splitAmountFlag(splitAmountFlag)
                        .build())
                .build();
        if (seq != null) {
            tagConfig.setSeq(seq);
        }
        return tagConfig;
    }

    private void checkExport(String bizCodeFlag, String splitAmountFlag, Boolean weChatSupported, Optional<LoanStagePlanTagConfig.Export> exportOptional) {
        if (!exportOptional.isPresent()) {
            if (bizCodeFlag != null || splitAmountFlag != null || weChatSupported != null) {
                throw new IllegalArgumentException("校验结果有误" + exportOptional.orElse(null));
            }
            return;
        }
        LoanStagePlanTagConfig.Export export = exportOptional.get();
        Assert.assertEquals(bizCodeFlag, export.getBizCodeFlag());
        Assert.assertEquals(splitAmountFlag, export.getSplitAmountFlag());
    }
}

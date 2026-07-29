package cn.sunline.cls.param.enums;

import org.assertj.core.util.Lists;

import java.util.List;

/**
 * <pre>
 * 还款扩展参数
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/21
 */
public enum RepayExtraKey {

    /**
     * 还款入账试算扩展参数
     */
    REPAY_INCOME_TRIAL(Lists.newArrayList("trialMode", "GRAY_FLAG")),

    ;


    private List<String> extraKey;

    RepayExtraKey(List<String> extraKey) {
        this.extraKey = extraKey;
    }

    public List<String> getExtraKey() {
        return extraKey;
    }

}

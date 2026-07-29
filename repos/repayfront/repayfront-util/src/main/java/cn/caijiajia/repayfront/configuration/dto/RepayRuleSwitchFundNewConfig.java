package cn.caijiajia.repayfront.configuration.dto;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 还款规则切换资金新配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/3/5
 */
@Getter
@Setter
public class RepayRuleSwitchFundNewConfig {

    /**
     * 轻资产是否资金还款配置(新)-切换开关
     */
    private boolean lightAssetSwitchFundNewConf = false;
    /**
     * 轻资产是否资金还款配置(新)-是否全量切换
     */
    private boolean lightAssetSwitchFundNewCompleted = false;
    /**
     * 轻资产是否资金还款配置(新)-非全量配置:资金 + Uid前缀灰度
     */
    private Map<String, List<String>> lightAssetSwitchFundNewGray = Maps.newHashMap();
    /**
     * 还款配置从资金(老)配置获取日志打印
     */
    private boolean logRepayRuleOld = true;
    /**
     * 还款配置从资金(新)配置获取日志打印
     */
    private boolean logRepayRuleNew = true;
    /**
     * 还款配置灰度结果日志打印
     */
    private boolean logRepayRuleConfigGray = true;
    /**
     * 分布概率
     */
    private int asyncCheckLightAssetProbability = 10;
    /**
     * 权重总数
     */
    private int asyncCheckLightAssetWeight = 1000;
    /**
     * 是否异步校验
     */
    private boolean asyncCheckLightAsset = false;
    /**
     * 还款规则校验失效字段
     */
    private List<String> lightAssetRepayRuleInvalidFields = Lists.newArrayList();

}

package cn.caijiajia.repayfront.configuration.dto;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 还款规则配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/3/5
 */
@Getter
@Setter
public class RepayRuleSwitchAccountingConfig {

    /**
     * 还款配置通过账务车间获取日志打印
     */
    private boolean logRepayRule = true;
    /**
     * 支付工具是否读取账务车间切换开关
     */
    private boolean repayToolSwitchConf = false;
    /**
     * 灵活还款是否读取账务车间切换开关
     */
    private boolean freeRepaySwitchConf = false;
    /**
     * 还款控制模块是否读取账务车间切换开关
     */
    private boolean repayControlModuleSwitchConf = false;
    /**
     * 还款检查模块是否读取账务车间切换开关
     */
    private boolean repayCheckModuleSwitchConf = false;
    /**
     * 还款黑暗期是否读取账务车间切换开关
     */
    private boolean repayDarkPeriodSwitchConf = false;
    /**
     * 按还款方式切换账务车间灰度配置
     */
    private List<RepayRuleSwitchGrayConfig> repayRuleSwitchGrayConfigs = Lists.newArrayList();

}

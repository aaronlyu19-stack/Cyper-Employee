package cn.caijiajia.repayfront.configuration.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * <pre>
 * 还款置灰模式配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/3/5
 */
@Getter
@Setter
public class GrayCheckModeConfig {

    /**
     * 是否启用还款置灰模式
     */
    private boolean enabled = false;
    /**
     * uid前缀列表，为空表示适用于全部uid
     */
    private List<String> uidPrefixList;
    /**
     * 还款置灰模式日志打印开关
     */
    private boolean printLog = true;
}

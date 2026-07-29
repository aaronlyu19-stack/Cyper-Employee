package cn.caijiajia.channelcore.service.bo.common;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 流程API策略化改造灰度配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/9/19
 */
@Getter
@Setter
public class ChannelStrategyGrayConfig {

    /**
     * 撞库策略化灰度开关
     */
    private String accessStrategyGray = "false";
    /**
     * 撞库策略化灰度前缀（身份证号md5）
     */
    private List<String> accessStrategyPrefix = Lists.newArrayList();
    /**
     * 撞库策略化灰度渠道
     */
    private List<String> accessStrategyChannel = Lists.newArrayList();
    /**
     * 进件策略化灰度开关
     */
    private String creditStrategyGray = "false";
    /**
     * 进件策略化灰度前缀（身份证号md5）
     */
    private List<String> creditStrategyPrefix = Lists.newArrayList();
    /**
     * 进件策略化灰度渠道
     */
    private List<String>  creditStrategyChannel = Lists.newArrayList();

    /**
     * 渠道-撞库策略降级配置
     */
    private Map<String, Map<String, AccessStrategyReduceConfig>> accessStrategyReduce = Maps.newHashMap();
}

package cn.caijiajia.channelcore.service.bo.common;

import com.google.common.collect.Lists;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * <pre>
 * 业务类型金额配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/9/19
 */
@Getter
@Setter
public class BusinessTypeLimitConfig {

    /**
     * 渠道服务降级配置
     */
    private List<LendLimitConfig> lendLimitConfigs = Lists.newArrayList();
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 叶子节点业务类型
     */
    private String lastNodeBusinessType;

    /**
     * 渠道服务降级配置
     */
    @Getter
    @Setter
    public static class LendLimitConfig {

        /**
         * 期数
         */
        private Integer term;
        /**
         * 最高可借金额
         */
        private Integer maxAmt;
        /**
         * 最低可借金额
         */
        private Integer minAmt;
    }
}

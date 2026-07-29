package cn.caijiajia.lendengine.configuration;

import lombok.Getter;
import lombok.Setter;

/**
 * bizflow key 配置
 *
 * @author 付晓飞
 * @date 2024/2/18 2:30 下午
 */
@Getter
@Setter
public class BizFlowKeyConfig {

    /**
     * HEngine 排序策略空跑 bizflow
     */
    private String hengineRouterBizFlowKey;

}

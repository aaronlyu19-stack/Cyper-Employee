package cn.caijiajia.channelcoreapi.domain.access;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.access.AccessType;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 撞库策略处理
 *
 * @author 黄士民
 * @date 2025/1/6 10:06
 */
@Getter
@Setter
public class AccessStrategyOutBO {

    /**
     * 撞库类型
     */
    private AccessType accessType;
    /**
     * 是否降级
     */
    private Indicator accessDegradation;
    /**
     * 是否跳过撞库
     */
    private Indicator skipAccess;


}

package cn.caijiajia.fundcore.annotation;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;

import java.lang.annotation.*;

/**
 * 支持bizflow的状态值
 *
 * @author zengxiaojie
 */
@Inherited
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface SupportBizFlowStatus {

    /**
     * 支持的状态
     *
     * @return
     */
    StageOrderLifeCycleStatusEnum value();

}

package cn.caijiajia.fundcore.annotation;

import cn.caijiajia.fundcore.service.standard.constant.FundBizFlowProcessNameEnum;

import java.lang.annotation.*;

/**
 * Created by huangshimin on 2023-04-12.
 */
@Inherited
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface BizFlowName {

    /**
     * 流程节点信息描述
     *
     * @return
     */
    FundBizFlowProcessNameEnum value();
}

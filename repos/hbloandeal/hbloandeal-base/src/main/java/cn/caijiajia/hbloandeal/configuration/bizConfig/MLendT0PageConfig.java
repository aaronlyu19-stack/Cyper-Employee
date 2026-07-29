package cn.caijiajia.hbloandeal.configuration.bizConfig;

import cn.caijiajia.business.starter.annotations.BizMetadata;
import cn.caijiajia.business.starter.annotations.Unique;
import lombok.Getter;
import lombok.Setter;

/**
 * Title: 借款T0加载页面配置
 * Description: 借款T0加载页面配置
 * Copyright: 数禾科技 Copyright(c) 2022-02-16
 * Encoding: UNIX UTF-8
 *
 * @author configservice
 */
@BizMetadata("LendT0PageConfig")
@Getter
@Setter
public class MLendT0PageConfig {
    /**
     * 借款金额文案
     */
    private String lendAmountKey;
    /**
     * h5路由链接
     */
    private String mPassRouteUrl;

    /**
     * 轻资产h5路由链接
     */
    private String lightMPassRouteUrl;
    /**
     * 底部按钮
     */
    private MButtonInfo buttonInfo;
    /**
     * 唯一编码
     */
    @Unique
    private String id;
}

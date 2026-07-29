package cn.caijiajia.hbloandeal.configuration.bizConfig;

import cn.caijiajia.business.starter.annotations.BizMetadata;
import cn.caijiajia.business.starter.annotations.Unique;
import lombok.Getter;
import lombok.Setter;

/**
 * Title: 按钮信息
 * Description: 按钮信息
 * Copyright: 数禾科技 Copyright(c) 2022-02-16
 * Encoding: UNIX UTF-8
 *
 * @author configservice
 */
@BizMetadata("ButtonInfo")
@Getter
@Setter
public class MButtonInfo {
    /**
     * 按钮链接
     */
    private String url;
    /**
     * 按钮文案
     */
    private String text;
    /**
     * 按钮是否可用
     */
    private Boolean enable;
    /**
     * 唯一编码
     */
    @Unique
    private String id;
}

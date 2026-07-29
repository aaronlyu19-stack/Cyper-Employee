/*
 * Copyright (C) 2016 YuWei. All rights reserved.
 * You can get our information at http://www.zhixindu.com
 * Anyone can't use this file without our permission.
 */
package cn.caijiajia.accountingoperation.common.constants;

/**
 * @author xiajiyun
 */
public interface IEnum<T> {

    /**
     * 是否匹配
     *
     * @param value
     * @return
     */
    boolean matches(T value);

    /**
     * 是否匹配
     *
     * @param iEnum
     * @return
     */
    boolean matches(IEnum<T> iEnum);

    /**
     * 获取实例的描述
     *
     * @return
     */
    String getDesc();

    /**
     * 获取实例的值
     *
     * @return
     */
    T getValue();
}

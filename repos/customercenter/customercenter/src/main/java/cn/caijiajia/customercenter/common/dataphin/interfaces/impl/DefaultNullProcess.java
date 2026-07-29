package cn.caijiajia.customercenter.common.dataphin.interfaces.impl;

import cn.caijiajia.customercenter.common.dataphin.interfaces.DPIFiledValueErrorProcess;
import org.springframework.stereotype.Component;

import java.lang.annotation.Annotation;

/**
 * 默认为空处理
 *
 * @author 付晓飞
 * @date 2023/2/23 3:22 下午
 */
@Component
public class DefaultNullProcess implements DPIFiledValueErrorProcess {

    @Override
    public Object errorProcess(Object sourceVal, Exception e, Annotation dpColumn, Class type) {
        return null;
    }
}

package cn.caijiajia.customercenter.common.dataphin.interfaces.impl;

import cn.caijiajia.customercenter.common.dataphin.interfaces.DPIFiledValueErrorProcess;
import org.springframework.stereotype.Component;

import java.lang.annotation.Annotation;
import java.math.BigDecimal;

/**
 * 默认为0处理
 *
 * @author 付晓飞
 * @date 2023/2/23 3:22 下午
 */
@Component
public class DefaultZeroProcess implements DPIFiledValueErrorProcess {

    @Override
    public Object errorProcess(Object sourceVal, Exception e, Annotation dpColumn, Class type) {
        if (BigDecimal.class.equals(type)) {
            return new BigDecimal(0);
        }
        return 0;
    }
}

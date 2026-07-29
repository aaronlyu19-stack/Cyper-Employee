package cn.caijiajia.customercenter.common.dataphin.interfaces.impl;

import cn.caijiajia.customercenter.common.dataphin.interfaces.DPIFiledValueErrorProcess;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.springframework.stereotype.Component;

import java.lang.annotation.Annotation;

/**
 * 抛出异常的处理
 *
 * @author 付晓飞
 * @date 2023/2/23 3:24 下午
 */
@Component
public class ThrowExceptionProcess implements DPIFiledValueErrorProcess {

    @Override
    public Object errorProcess(Object sourceVal, Exception e, Annotation dpColumn, Class type) {
        throw new CjjClientException(e);
    }
}

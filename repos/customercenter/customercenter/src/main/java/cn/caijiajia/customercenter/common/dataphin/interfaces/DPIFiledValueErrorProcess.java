package cn.caijiajia.customercenter.common.dataphin.interfaces;

import java.lang.annotation.Annotation;

/**
 * dp字段值异常时处理
 *
 * @author 付晓飞
 * @date 2023/2/23 3:10 下午
 */
public interface DPIFiledValueErrorProcess {

    /**
     * dp字段值异常时处理
     * @param sourceVal     dp中数据值
     * @param e             异常信息
     * @param dpColumn      列属性
     * @param type
     * @return      默认值
     */
    Object errorProcess(Object sourceVal, Exception e, Annotation dpColumn, Class type);

}

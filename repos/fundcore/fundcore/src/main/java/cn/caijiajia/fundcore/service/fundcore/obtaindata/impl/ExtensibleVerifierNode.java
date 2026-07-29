package cn.caijiajia.fundcore.service.fundcore.obtaindata.impl;

import cn.caijiajia.fundcore.util.ObtaionNullDataException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.util.ClassUtils;

import java.beans.PropertyDescriptor;
import java.util.regex.Pattern;
@Slf4j
public class ExtensibleVerifierNode extends BaseExecuteVerifierNode {
    private String expend;

    private ExpendType expendType;

    private Pattern pattern;


    public ExtensibleVerifierNode(String currentPath, String filedKey,String expend) {
        super(currentPath, filedKey);
        analysisExpend(expend);
    }

    private void analysisExpend(String expend){
        expendType=ExpendType.REGULAR;
        if(expend.contains(":")){
            int index = expend.indexOf(":");
            String type = expend.substring(0, index).toUpperCase();
            expend=expend.substring(index+1,expend.length());
            switch (type){
                case "S":
                    expendType=ExpendType.SET_VALUE;
                    break;
                case "P":
                    expendType=ExpendType.REGULAR;
                    pattern=Pattern.compile(expend);
                    break;
                case "PS":
                    if(expend.contains(":")){
                        expendType=ExpendType.REGULAR_SET_VALUE;
                        String pattern = expend.substring(0, index).toUpperCase();
                        this.pattern=Pattern.compile(pattern);
                        expend=expend.substring(index+1,expend.length());
                    }else {
                        expendType=ExpendType.REGULAR;
                        pattern=Pattern.compile(expend);
                    }
                    return;
                 default:
                     throw new IllegalArgumentException("不支持的类型:"+type+"语法:"+expend);
            }
        }
        this.expend=expend;
    }

    @Override
    Object postObjectPropertyValueNull(BeanWrapperImpl valueWrapper) {
        if(expendType.equals(ExpendType.SET_VALUE)){
            PropertyDescriptor propertyDescriptor = valueWrapper.getPropertyDescriptor(filedKey);
            Class <?> propertyType = propertyDescriptor.getPropertyType();
            //判断类型是否为String int之类的普通值 如果不是则 走josn格式化相关值
            if(ClassUtils.isPrimitiveOrWrapper(propertyType)||String.class.isAssignableFrom(propertyType)){
                try {
                    valueWrapper.setPropertyValue(filedKey,expend);
                    return valueWrapper.getPropertyValue(filedKey);
                } catch (Exception e) {
                    log.warn("无法设置对应默认值 请检查相关类型={},字段={}",valueWrapper.getWrappedClass().getSimpleName(),filedKey);
                    return null;
                }
            }else {
                //否则走json格式的方式设置
                try {
                    valueWrapper.setPropertyValue(filedKey, JSONObject.parseObject(expend,propertyType));
                    return valueWrapper.getPropertyValue(filedKey);
                } catch (Exception e) {
                    log.warn("无法设置对应默认值 请检查相关类型={},字段={}",valueWrapper.getWrappedClass().getSimpleName(),filedKey);
                    return null;
                }
            }
        }else {
            return super.postObjectPropertyValueNull(valueWrapper);

        }
    }

    @Override
    Object postObjectPropertyValueNotNull(BeanWrapperImpl beanWrapper,Object property) {
        if(expendType.equals(ExpendType.SET_VALUE)){
            return null;
        }
        if(property instanceof String){
            boolean matches = pattern.matcher((String) property).matches();
            if(ExpendType.REGULAR_SET_VALUE.equals(expendType)&&matches){
                PropertyDescriptor propertyDescriptor = beanWrapper.getPropertyDescriptor(filedKey);
                Class <?> propertyType = propertyDescriptor.getPropertyType();
                //判断类型是否为String int之类的普通值 如果不是则 走josn格式化相关值
                if(ClassUtils.isPrimitiveOrWrapper(propertyType)||String.class.isAssignableFrom(propertyType)){
                    try {
                        beanWrapper.setPropertyValue(filedKey,expend);
                    } catch (Exception e) {
                        log.warn("无法设置对应默认值 请检查相关类型={},字段={}",beanWrapper.getWrappedClass().getSimpleName(),filedKey);
                        return null;
                    }
                }else {
                    //否则走json格式的方式设置
                    try {
                        beanWrapper.setPropertyValue(filedKey, JSONObject.parseObject(expend,propertyType));
                    } catch (Exception e) {
                        log.warn("无法设置对应默认值 请检查相关类型={},字段={}",beanWrapper.getWrappedClass().getSimpleName(),filedKey);
                        return null;
                    }
                }
            }
            if(ExpendType.REGULAR.equals(expendType)&&!matches){
                throw new ObtaionNullDataException(property.getClass().getSimpleName()+"."+filedKey,"不符合正则表达式"+pattern.toString());

            }

        }
        return super.postObjectPropertyValueNotNull(beanWrapper,property);
    }

    enum ExpendType{
        REGULAR,SET_VALUE,REGULAR_SET_VALUE
    }




}

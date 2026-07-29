package cn.caijiajia.fundcore.service.fundcore.obtaindata.impl;

import cn.caijiajia.fundcore.util.ObtaionNullDataException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.InvalidPropertyException;
import org.springframework.beans.PropertyAccessException;

import java.util.Map;

@Slf4j
abstract class BaseExecuteVerifierNode{
    protected String currentPath;
    protected String filedKey;
    public BaseExecuteVerifierNode(String currentPath,String filedKey){
        this.currentPath=currentPath;
        this.filedKey=filedKey;
    }

    public Object verify(Object value) throws ObtaionNullDataException {
        if(value==null){
            throw new ObtaionNullDataException(currentPath+"."+filedKey+"的父类类型为空",currentPath+"."+filedKey);
        }
        try {
            BeanWrapperImpl beanWrapper = new BeanWrapperImpl(value);
            if(value instanceof Map){
               return  postObjectPropertyValueNotNull(beanWrapper,value);
            }
            Object propertyValue = beanWrapper.getPropertyValue(filedKey);
            if(propertyValue==null){
                //
                Object wrapper = postObjectPropertyValueNull(beanWrapper);
                if(wrapper!=null){
                    return wrapper;
                }else {
                    throw new ObtaionNullDataException(value.getClass().getSimpleName()+"."+filedKey+"is Null",currentPath+"."+filedKey);
                }
            }else {
                Object newObject = postObjectPropertyValueNotNull(beanWrapper, propertyValue);
                if(newObject!=null){
                    return newObject;
                }
            }
            return propertyValue;
        } catch (InvalidPropertyException |PropertyAccessException e) {
            //如果是没有相关值获取配置相关的值错误 打印日志 忽略相关值
            log.warn("相关属性 或者相关值无法访问 key={}",value.getClass().getSimpleName()+"."+filedKey);
            return null;
        }
    }

     Object postObjectPropertyValueNull(BeanWrapperImpl valueWrapper){

        return null;
    }
     Object postObjectPropertyValueNotNull(BeanWrapperImpl beanWrapper,Object property){
        return  null;
    }
}

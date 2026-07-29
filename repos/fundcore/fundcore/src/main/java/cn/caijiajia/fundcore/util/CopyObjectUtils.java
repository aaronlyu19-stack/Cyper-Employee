package cn.caijiajia.fundcore.util;

import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.InvalidPropertyException;

import java.beans.PropertyDescriptor;

public abstract class CopyObjectUtils {
    public static <T> void copy(T source,T dest){
        if(source==null||dest==null){
            return;
        }
        BeanWrapperImpl sourceWrapper = new BeanWrapperImpl(source);
        BeanWrapperImpl destWrapper = new BeanWrapperImpl(dest);
        for (PropertyDescriptor propertyDescriptor : sourceWrapper.getPropertyDescriptors()) {
            try {
                destWrapper.getPropertyDescriptor(propertyDescriptor.getName());
                Object propertyValue = sourceWrapper.getPropertyValue(propertyDescriptor.getName());
                if(propertyValue!=null){
                    destWrapper.setPropertyValue(propertyDescriptor.getName(),propertyValue);
                }
            } catch (InvalidPropertyException e) {
                //忽略 因为可能不存在这个属性
            }
        }
    }
}

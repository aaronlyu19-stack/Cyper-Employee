package cn.caijiajia.fundcore.bo.common;

import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.BeansException;
import org.springframework.beans.InvalidPropertyException;

public  abstract class AbstractCommonInfoPushBo implements CommonInfoPushBo {
    private transient BeanWrapperImpl beanWrapper;

    public AbstractCommonInfoPushBo(){
        beanWrapper=new BeanWrapperImpl(this);
    }



    protected Boolean isSelf(String key){
        if(key.contains(".")){
            return false;
        }
        try {
            beanWrapper.getPropertyDescriptor(key);
            return true;
        } catch (InvalidPropertyException e) {
            return false;
        }
    }

    protected Boolean attchSelf(String key,Object value){
        try {
            beanWrapper.setPropertyValue(key,value);
            return true;
        } catch (BeansException e) {
            return false;
        }
    }

    protected Object getAttchSelf(String key){
        return beanWrapper.getPropertyValue(key);

    }
    protected void unAcctchSelf(String key){
        try{
            beanWrapper.setPropertyValue(key,null);
        }catch (Exception e){
            //忽略
        }
    }
}

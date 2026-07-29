package cn.caijiajia.fundcore.bo.common;

import org.springframework.util.ClassUtils;

import java.util.Collection;
import java.util.Map;

public interface CommonInfoPushBo {
   Boolean attch(String key,Object value);
   default Boolean attch(Object value){
       if(ClassUtils.isPrimitiveOrWrapper(value.getClass())){
           return false;
       }
       if(value instanceof Collection||value instanceof Map||value instanceof String){
           return false;
       }
      return attch(value.getClass().getSimpleName(),value);
   };
   void  unAcctch(String key);

    default  <T> T getAttch(Class<T> req){
        if(ClassUtils.isPrimitiveOrWrapper(req)){
            return null;
        }
        if(Collection.class.isAssignableFrom(req)||Map.class.isAssignableFrom(req)||String.class.isAssignableFrom(req)){
            return null;
        }
        return getAttch(req.getSimpleName(),req);
    }

   <T> T getAttch(String key,Class<T> req);

    Object getAttch(String key);
}

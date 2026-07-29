package cn.caijiajia.fundcore.service.fundcore.obtaindata.impl;

import cn.caijiajia.fundcore.util.ObtaionNullDataException;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.InvalidPropertyException;
import org.springframework.beans.PropertyAccessException;

import java.util.Collection;
import java.util.List;
import java.util.Map;
@Slf4j
public class AggregateNode extends BaseExecuteVerifierNode {
    private ExtensibleVerifierNode extensibleVerifierNode;
    private IndexType indexType;
    private String index;

    public AggregateNode(String currentPath, String filedKey, String expend) {
        super(currentPath, filedKey);
        analysisExpend(expend);
    }

    private void analysisExpend(String expend) {

        try {
            Integer.valueOf(expend);
            this.indexType = IndexType.INT;
        } catch (NumberFormatException e) {
            this.indexType = IndexType.KEY;
        }
        index = expend;
    }


    @Override
    Object postObjectPropertyValueNotNull(BeanWrapperImpl beanWrapper, Object property) {
        //集合类型 判断是否为积累类型'
        if(property instanceof Collection){
            Collection property1 = (Collection) property;
            if(!IndexType.KEY.equals(indexType)){
                List<Object> objects = Lists.newArrayList();
                //如果期不等于index说明是需要集合中的某个元素的值
                for (Object o : property1) {
                    BeanWrapperImpl beanWrapper1 = new BeanWrapperImpl(o);
                    try {
                        Object propertyValue = beanWrapper1.getPropertyValue(index);
                        if(propertyValue==null){
                            throw new ObtaionNullDataException(property.getClass().getSimpleName()+"."+filedKey+"is NUll",currentPath+"."+filedKey);

                        }else {
                            objects.add(o);
                        }
                    } catch (PropertyAccessException|InvalidPropertyException e) {
                        log.warn("属性访问异常 list中却是相关属性={}",o.getClass().getSimpleName()+"."+filedKey);
                    }
                }
                if(CollectionUtils.isEmpty(objects)){
                    return null;
                }else {
                    return objects;
                }
            }
            Integer indexInt = Integer.valueOf(index);
            if(indexInt>property1.size()){
                throw new ObtaionNullDataException(property.getClass().getSimpleName()+"."+filedKey+"size 小于"+indexInt,currentPath+"."+filedKey);
            }
            Object o = property1.toArray()[indexInt];
            if(o ==null){
                throw new ObtaionNullDataException(property.getClass().getSimpleName()+"."+filedKey+"index:"+indexInt+"is null",currentPath+"."+filedKey);

            }
            return o;

        }else {
            if(property instanceof Map){
                Map property1 = (Map) property;
                Object key=null;
                for (Object mapKey : property1.keySet()) {
                    if(index.equals(mapKey.toString())){
                        key=mapKey;
                    }
                }
                if(key==null){
                    throw new ObtaionNullDataException(property.getClass().getSimpleName()+"."+filedKey+"key"+index+"不存在",currentPath+"."+filedKey);

                }
                Object o = property1.get(key);
                if(o==null){
                    throw new ObtaionNullDataException(property.getClass().getSimpleName()+"."+filedKey+"key"+index+"存在 但是值为null",currentPath+"."+filedKey);

                }
                return o;

            }
        }

        //如果不为空
       return super.postObjectPropertyValueNotNull(beanWrapper, property);
    }

    enum IndexType {
        INT, KEY
    }
}

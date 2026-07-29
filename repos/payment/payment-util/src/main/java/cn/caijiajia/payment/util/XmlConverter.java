package cn.caijiajia.payment.util;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.converters.Converter;
import com.thoughtworks.xstream.converters.MarshallingContext;
import com.thoughtworks.xstream.converters.UnmarshallingContext;
import com.thoughtworks.xstream.io.HierarchicalStreamReader;
import com.thoughtworks.xstream.io.HierarchicalStreamWriter;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;

/**
 * Created by qmac on 17/4/7.
 */
@Slf4j
public class XmlConverter implements Converter {
    @Override
    public void marshal(Object source, HierarchicalStreamWriter writer, MarshallingContext marshallingContext) {
        try {
            Field[] fields = source.getClass().getDeclaredFields();
            for (Field field : fields) {
                field.setAccessible(true);
                if( field.get(source)  == null){
                    continue;
                }
                XStreamAlias fieldAlias = field.getAnnotation(XStreamAlias.class);
                if( fieldAlias != null ){
                    writer.startNode(fieldAlias.value());
                }else{
                    writer.startNode(field.getName());
                }
                writer.setValue(String.valueOf(field.get(source)));
                writer.endNode();
            }
        }catch (Exception e){
            throw new CjjClientException(e);
        }
    }

    @Override
    public Object unmarshal(HierarchicalStreamReader hierarchicalStreamReader, UnmarshallingContext unmarshallingContext) {
        return null;
    }

    @Override
    public boolean canConvert(Class aClass) {
        return false;
    }
}

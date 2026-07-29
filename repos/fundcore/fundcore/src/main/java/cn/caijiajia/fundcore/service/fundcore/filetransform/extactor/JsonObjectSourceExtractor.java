package cn.caijiajia.fundcore.service.fundcore.filetransform.extactor;

import cn.caijiajia.framework.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import org.springframework.util.ClassUtils;

/**
 *数据格式为Json格式的数据
 * 支持type 来转换提前数据的类型 类型为权限定名
 */
public class JsonObjectSourceExtractor implements SettableFileSourceExtractor {
    private Object value;

    public JsonObjectSourceExtractor(){

    }

    public JsonObjectSourceExtractor(String source){
        JSONObject jsonObject=JSONObject.parseObject(source);
        if(jsonObject.containsValue("type")){
            String className = jsonObject.getString("type");
            jsonObject.remove("type");
            try {
                Class <?> aClass = ClassUtils.forName(className, null);
                value=JSONObject.parseObject(jsonObject.toJSONString(),aClass);
            } catch (ClassNotFoundException e) {
                throw new CjjClientException(1001,"json格式的类不存在 请检查对于的类型是否正确 className"+className,e);
            }
        }else {
            value=jsonObject;
        }
    }

    @Override
    public Object extractor() {
        return value;
    }

    @Override
    public FileSourceExtractor setSource(String source) {
       return new JsonObjectSourceExtractor(source);
    }
}

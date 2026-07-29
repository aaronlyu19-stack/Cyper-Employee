package cn.sunline.cls.param.bpm;

import cn.sunline.cls.param.facility.JudgeUtil;
import cn.sunline.cls.param.infrastructure.shared.enums.OptTypeDef;
import cn.sunline.common.KC;
import com.alibaba.fastjson.JSONObject;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author zzq
 * @date 2020/6/20
 *
 * T 转换前类型
 * U 转换后类型
 */
public interface BpmProvider<T,U> {


    /**
     * @return
     * @exception
     * @author zzq
     * @date 2020/6/20 7:47 下午
     * <p>
     *    过滤出有效字段
     * </p>
     */
    Object filterValidFiled(T t) throws Exception;


    /**
     * @param u  需要被翻译的对象
     * @return 翻译完对象的json串
     * @exception
     * @author zzq
     * @date 2020/6/20 7:47 下午
     * <p>
     *     对传入的对象字段进行翻译中文
     * </p>
     */
    String translate(U u,OptTypeDef optType)throws  Exception;



    /**
     * @param t1  对象1
     * @param t2 对象2
     * @return 差异的字段 以 "," 隔开返回
     * @exception
     * @author zzq
     * @date 2020/6/22 9:42 上午
     * <p>
     *    传入 对比出差异字段
     * </p>
     */
    default  String contrastDifference(U t1,U t2) throws  Exception {
        if(t2 == null) {
            return KC.json.serializerNoType(Arrays.asList(t1.getClass().getDeclaredFields()).stream().map(Field::getName).collect(Collectors.toList()));
        }
        if (t1 == null) {
            return KC.json.serializerNoType(Arrays.asList(t2.getClass().getDeclaredFields()).stream().map(Field::getName).collect(Collectors.toList()));
        }
        Set<String> judgeObjecr = JudgeUtil.process(t1, t2);
        String serializerNoType = KC.json.serializerNoType(judgeObjecr);
        return serializerNoType;
    }

    /**
     * @return
     * @exception
     * @author zzq
     * @date 2020/7/3 5:58 下午
     * <p>
     *      字段如果是map、 list类型，转换为string类型
     *      {
     *          "a" : {
     *             "abc": "dbc",        =======>  {"a":"abc:dbc,dsa:dassd","c":"d"}
     *             "dsa": "dassd"
     *          }
     *          "c" : "d"
     *      }
     * </p>
     */
    default String objectField2Str(String str){
        HashMap<Object, Object> newMap = new HashMap<>();
        JSONObject jsonObj = JSONObject.parseObject(str);
        Map<Object, Object> oldMap = (Map)jsonObj;
        Set<Map.Entry<Object, Object>> entrySet = oldMap.entrySet();
        for (Map.Entry<Object, Object> entry : entrySet) {
            Object obj = entry.getValue();
            String value = String.valueOf(obj);
            if(value.contains("\"")){
                value = value.replace("\"", "");
                int length = value.length()-1;
                value = value.substring(1, length);
            }
            newMap.put(entry.getKey(), value);
        }
        String serializerNoType = KC.json.serializerNoType(newMap);
        return serializerNoType;
    }



}

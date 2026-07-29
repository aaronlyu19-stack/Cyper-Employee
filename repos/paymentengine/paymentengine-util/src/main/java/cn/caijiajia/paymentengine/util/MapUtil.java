package cn.caijiajia.paymentengine.util;

import java.util.HashMap;

/**
 * map工具
 *
 * @author: wuqingwu
 * @create: 2025/04/11 16:04
 */
public class MapUtil {

    public static HashMap<String,Object> buildHashMap(String... KeyValuePairs) {
        HashMap<String,Object> map = new HashMap();

        for(int i = 0; i < KeyValuePairs.length; i += 2) {
            if (KeyValuePairs[i] != null) {
                map.put(KeyValuePairs[i], KeyValuePairs[i + 1]);
            }
        }

        return map;
    }

}

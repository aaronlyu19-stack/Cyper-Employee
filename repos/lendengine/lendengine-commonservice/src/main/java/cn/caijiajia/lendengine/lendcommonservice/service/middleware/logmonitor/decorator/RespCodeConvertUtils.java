package cn.caijiajia.lendengine.lendcommonservice.service.middleware.logmonitor.decorator;

import cn.caijiajia.tradecommon.tradebase.inf.IErrorRepCode;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

/**
 * @author limingliang
 */
public class RespCodeConvertUtils {

    private RespCodeConvertUtils() {
    }

    private static final List<Integer> IGNORED_CODE = Lists.newArrayList(
            1002,
            2001,21000,22000
    );

    public static Map<String, String> convertRespCodeMap(IErrorRepCode[] errorRepCodeArray) {
        Map<String, String> map = Maps.newHashMap();
        for (IErrorRepCode value : errorRepCodeArray) {
            map.put(Integer.toString(value.getCode()), value.getMsg());
        }
        removeIgnoreCode(map);
        return map;
    }

    private static void removeIgnoreCode(Map<String, String> map) {
        for (Integer codeIgnored : IGNORED_CODE) {
            map.remove(codeIgnored.toString());
        }
    }
}

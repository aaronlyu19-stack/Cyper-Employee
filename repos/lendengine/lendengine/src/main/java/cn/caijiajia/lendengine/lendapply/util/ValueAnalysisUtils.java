package cn.caijiajia.lendengine.lendapply.util;

import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * @author limingliang
 */
@Slf4j
public class ValueAnalysisUtils {

    private ValueAnalysisUtils() {
    }

    public static <T> T warnForEmpty(T obj, String valueDesc) {
        if (obj == null) {
            LELog.warn(log, null, () -> "要求校验的值为空值:" + valueDesc);
            return null;
        }
        if (obj instanceof String) {
            String objStr = (String) obj;
            if (StringUtils.isBlank(objStr)) {
                LELog.warn(log, null, () -> "要求校验的值为空字符串:" + valueDesc);
                return obj;
            }
        }
        return obj;
    }
}

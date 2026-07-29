package cn.caijiajia.lendengine.lendapply.bizflow.util;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;

import java.util.Map;
import java.util.Optional;

/**
 * @author liMingLiang
 */
@Slf4j
public class BizFlowContextUtils {

    private BizFlowContextUtils() {
    }

    public static void addFact(ProcessContext<?> processContext, IElementProvided factProvided, Object value) {
        processContext.addFact(factProvided.getKey(), value);
    }

    public static void removeFact(ProcessContext<?> processContext, IElementProvided factProvided) {
        Map<String, Object> factMap = processContext.getFacts();
        if (factMap == null) {
            return;
        }
        factMap.remove(factProvided.getKey());
    }

    public static Optional<String> getFactString(ProcessContext<?> processContext, IElementProvided factProvided) {
        Map<String, Object> factMap = processContext.getFacts();
        return Optional.ofNullable(MapUtils.getString(factMap, factProvided.getKey()));
    }

    public static Optional<Boolean> getFactBoolean(ProcessContext<?> processContext, IElementProvided factProvided) {
        Map<String, Object> factMap = processContext.getFacts();
        return Optional.ofNullable(MapUtils.getBoolean(factMap, factProvided.getKey()));
    }

    public static Optional<String> getFactString(ProcessContext<?> processContext, String factProvided) {
        Map<String, Object> factMap = processContext.getFacts();
        return Optional.ofNullable(MapUtils.getString(factMap, factProvided));
    }

    /**
     * 获取fact对象
     *
     * @param processContext 上下文
     * @param factProvided   key
     * @param cls            需要转换的对象类型
     * @param <T>            需要转换的对象类型
     * @return 如果转换成功返回，否则返回空
     */
    public static <T> Optional<T> getFactObj(ProcessContext<?> processContext, IElementProvided factProvided, Class<T> cls) {
        Map<String, Object> factMap = processContext.getFacts();
        Object obj = MapUtils.getObject(factMap, factProvided.getKey());
        if (obj == null) {
            return Optional.empty();
        }
        if (cls.isInstance(obj)) {
            return Optional.of(cls.cast(obj));
        }
        try {
            if (obj instanceof String) {
                return Optional.ofNullable(JSON.parseObject((String) obj, cls));
            }
            return Optional.ofNullable(JSON.parseObject(JSON.toJSONString(obj), cls));
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("fact转换异常", factProvided.getKey(), obj));
            return Optional.empty();
        }
    }

}

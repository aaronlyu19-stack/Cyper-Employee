package cn.caijiajia.repayengine.util.dto;

import lombok.Data;
import org.apache.commons.compress.utils.Lists;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2019-05-19
 */
@Data
public class LogPayLoad {

    /**
     * 简短描述
     */
    private String msg;

    /**
     * 对象负载
     */
    private Object load;

    /**
     * 标签
     */
    private List<String> tag;

    public static LogPayLoad of(String msg, Object load) {
        LogPayLoad self = new LogPayLoad();
        self.load = load;
        self.msg = msg;
        return self;
    }

    public static LogPayLoad addTag(LogPayLoad logPayLoad, String tag) {
        logPayLoad = fetchLogPayLoad(logPayLoad);
        fetchTagList(logPayLoad).add(tag);
        return logPayLoad;
    }

    private static List<String> fetchTagList(LogPayLoad logPayLoad) {
        if (logPayLoad.getTag() == null) {
            logPayLoad.setTag(Lists.newArrayList());
        }
        return logPayLoad.getTag();
    }

    private static LogPayLoad fetchLogPayLoad(LogPayLoad logPayLoad) {
        if (logPayLoad == null) {
            logPayLoad = new LogPayLoad();
        }
        return logPayLoad;
    }
}

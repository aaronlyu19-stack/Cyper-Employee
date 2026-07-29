package cn.caijiajia.loancore.component.service.income;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author wangzhicheng
 **/
public class FileIncomeHandlerFactory {

    private static final Map<String, FileIncomeHandler> HANDLERS = new HashMap<>();

    /**
     * 注册实现类
     *
     * @param fileType 文件类型
     * @param handler 实现类
     */
    public static void register(String fileType, FileIncomeHandler handler) {
        if (Objects.isNull(HANDLERS.get(fileType))) {
            HANDLERS.put(fileType, handler);
        }
    }

    /**
     * 获取对应的文件处理器
     */
    public static FileIncomeHandler getHandler(String fileType) {
        FileIncomeHandler handler = HANDLERS.get(fileType);
        if (handler == null) {
            throw new IllegalArgumentException("不支持的文件类型: " + fileType);
        }
        return handler;
    }
}

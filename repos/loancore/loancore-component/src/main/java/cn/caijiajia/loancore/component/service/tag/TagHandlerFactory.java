package cn.caijiajia.loancore.component.service.tag;

import cn.caijiajia.loancore.common.type.TagKind;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

/**
 * TagHandler工厂类
 * @description: TagHandlerFactory
 * @author: zfl
 * @create: 2025-08-21 17:42
 **/
@Component
public class TagHandlerFactory {

    private static final Map<TagKind, AbstractTagHandler> PROCESSOR = new HashMap<>();
    @Autowired
    private Map<String, AbstractTagHandler> abstractTagHandlerMap;

    /**
     * 初始化
     */
    @PostConstruct
    public void start() {
        if (MapUtils.isEmpty(abstractTagHandlerMap)) {
            return;
        }
        abstractTagHandlerMap.forEach((key, value) -> {
            PROCESSOR.put(value.getTagKind(), value);
        });
    }

    /**
     * 获取jointManager
     *
     * @param tagKind 调账类型
     * @return AbstractTagHandler实现类
     */
    public static AbstractTagHandler getJointManager(TagKind tagKind) {
        AbstractTagHandler tagHandler = PROCESSOR.get(tagKind);
        ExceptionUtils.checkNotNull(tagHandler, "unSupport tagKind!");
        return tagHandler;
    }
}

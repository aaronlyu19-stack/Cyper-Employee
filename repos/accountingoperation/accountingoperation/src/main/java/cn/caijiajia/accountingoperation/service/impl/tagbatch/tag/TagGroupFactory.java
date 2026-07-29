package cn.caijiajia.accountingoperation.service.impl.tagbatch.tag;

import cn.caijiajia.accountingoperation.common.constants.tag.TagGroupEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Map;

import static cn.caijiajia.mvc.constants.GlobalErrorResponseConstants.COMMON_SERVER_ERROR_CODE;

/**
 * 打标service工厂
 * create date: 2020/9/9
 * @author yuzhimin
 */
@Component
public class TagGroupFactory {

    @Autowired
    private HandlerTagServiceImpl handlerTagService;

    @Autowired
    private ObtainTagServiceImpl obtainTagService;

    @Autowired
    private OutTableTagServiceImpl outTableTagService;

    @Autowired
    private ProcessTagServiceImpl processTagService;

    public Map<String, AbstractMarkTag> tagGroupMap = Maps.newHashMap();

    @PostConstruct
    private void init() {
        tagGroupMap.put(TagGroupEnum.PROCESS.name(), processTagService);
        tagGroupMap.put(TagGroupEnum.OUT_TABLE.name(), outTableTagService);
        tagGroupMap.put(TagGroupEnum.OBTAIN.name(), obtainTagService);
        tagGroupMap.put(TagGroupEnum.HANDLE.name(), handlerTagService);
    }

    /**
     * 获取标签处理对象
     * @param tagGroup
     * @return
     */
    public AbstractMarkTag getTagGroupClass(String tagGroup) {
        AbstractMarkTag markTag = tagGroupMap.get(tagGroup);
        if (markTag == null) {
            throw new CjjServerException(COMMON_SERVER_ERROR_CODE, "不支持对标签类型");
        }
        return markTag;
    }
}

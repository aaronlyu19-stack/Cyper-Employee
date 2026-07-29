package cn.caijiajia.channelcore.components.common.handle.service;


import cn.caijiajia.channelcore.components.common.handle.item.CodeMapFieldHandleVo;
import cn.caijiajia.channelcore.constants.channelfront.FiledHandleTypeEnum;
import org.springframework.stereotype.Service;

/**
 * code映射
 *
 * @author wuxiaoxing
 * @date 2023/4/26 17:08
 */
@Service
public class CodeMapFieldHandleService implements IFieldHandleService {

    static final String DEFAULT = "DEFAULT";

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.CODE_MAP.name();
    }

    /**
     * 根据提供的代码映射处理对象，获取对应源代码的映射结果。
     *
     * @param codeMapFieldHandleVo 包含代码映射信息和源代码的处理对象。其中，codeMap包含代码映射关系，sourceCode为待查询的源代码。
     * @return 如果找到与源代码匹配的映射，则返回该映射值；如果没有找到匹配项但存在默认映射，则返回默认映射值；如果两者都不存在，则返回null。
     */
    public Object codeMap(CodeMapFieldHandleVo codeMapFieldHandleVo) {
        // 检查是否存在与源代码匹配的映射
        if (codeMapFieldHandleVo.getCodeMap().containsKey(codeMapFieldHandleVo.getSourceCode())) {
            return codeMapFieldHandleVo.getCodeMap().get(codeMapFieldHandleVo.getSourceCode());
        }
        // 如果没有匹配项，返回默认映射值
        if (codeMapFieldHandleVo.getCodeMap().containsKey(DEFAULT)) {
            return codeMapFieldHandleVo.getCodeMap().get(DEFAULT);
        }
        // 默认返回
        return null;
    }
}

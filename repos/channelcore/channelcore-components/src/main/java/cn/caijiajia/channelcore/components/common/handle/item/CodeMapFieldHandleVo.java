package cn.caijiajia.channelcore.components.common.handle.item;

import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

/**
 * 数字处理vo
 * @author wuxiaoxing
 * @date 2023/5/4 17:08
 */
@Getter
@Setter
public class CodeMapFieldHandleVo {
    //源code
    private String sourceCode;

    //code集合
    private Map<String,Object> codeMap = new HashMap<>();

}

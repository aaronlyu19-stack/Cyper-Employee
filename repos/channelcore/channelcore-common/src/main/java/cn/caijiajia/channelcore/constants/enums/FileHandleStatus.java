package cn.caijiajia.channelcore.constants.enums;

import cn.hutool.core.collection.ListUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.compress.utils.Lists;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/30 17:43
 */
@Getter
@AllArgsConstructor
public enum FileHandleStatus {
    INIT("初始化"),
    FAIL("处理失败"),
    PROCESSING("处理中"),
    SUCCESS("处理成功");

    private String describe;


    public static final List<String> HANDLING_STATUS_LIST = ListUtil.toList(INIT.name(), PROCESSING.name());
}

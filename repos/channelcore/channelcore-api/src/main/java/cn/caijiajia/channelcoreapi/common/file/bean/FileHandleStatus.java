package cn.caijiajia.channelcoreapi.common.file.bean;

import cn.hutool.core.collection.ListUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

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
    FAILED("处理失败"),
    PROCESSING("处理中"),
    SUCCESS("处理成功");

    private String describe;


    public static final List<String> HANDLING_STATUS_LIST = ListUtil.toList(INIT.name(), PROCESSING.name());
}

package cn.caijiajia.channelcoreapi.common.file.bean;

import cn.caijiajia.channelcoreapi.constants.RecordFileTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文件类型枚举
 * @author xiayu
 * @date 2023/5/10 18:49
 */
@Getter
@AllArgsConstructor
public enum SyncFileTypeEnum {
    NORMAL("正常"),
    SNAPSHOT("快照"),
    ;
    private final String desc;
}

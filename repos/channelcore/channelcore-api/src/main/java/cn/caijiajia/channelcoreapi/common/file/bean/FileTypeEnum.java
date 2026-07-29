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
public enum FileTypeEnum {
    IDCARD_FRONT("身份证正面", RecordFileTypeEnum.ID_CARD_PHOTO),
    IDCARD_BACK("身份证反面", RecordFileTypeEnum.ID_CARD_PHOTO),
    FACE01("活体信息", RecordFileTypeEnum.FACE_PHOTO),
    CONTRACT("协议", RecordFileTypeEnum.CONTRACT),
    ;
    private final String desc;
    private final RecordFileTypeEnum recordFileTypeEnum;
}

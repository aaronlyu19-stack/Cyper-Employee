package cn.caijiajia.channelcore.difference.aqy.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 爱奇艺-图片类型
 * @author: xiajiyun
 * @createDate: 2023-02-14 7:24 下午
 */
@Getter
@AllArgsConstructor
public enum ImgTypeEnum {

    ID_FRONT("ID_FRONT", "身份证正面"),
    ID_BACK("ID_BACK","身份证反面"),
    FACE("FACE","活体"),
    ;

    private String value;
    private String desc;

}

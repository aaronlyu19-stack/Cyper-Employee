package cn.caijiajia.channelcore.difference.vivo.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 图片类型
 * @author: xiajiyun
 * @createDate: 2023-04-25 4:23 下午
 */
@Getter
@AllArgsConstructor
public enum ImgTypeEnum {

    //    1-身份证人像面；2-身份证国徽面；3-活体图片（授信）
    ID_CARD_FRONT("身份证人像面"),
    ID_CARD_BACK("身份证国徽面"),
    FACE("活体图片"),
    ;

    private String desc;
}

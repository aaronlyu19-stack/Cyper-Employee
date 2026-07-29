package cn.caijiajia.channelcore.difference.fql.constants.authority;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @description: 鉴权方式
 * @author: xiajiyun
 * @createDate: 2023-04-06 11:06 上午
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum AuthTypeEnum {
    // 已约定默认都需要鉴权，如果已经绑过卡，短信不发资方短信
    SMS_AUTHORITY(1, "需要短信鉴权"),
//    FACE_AUTHORITY(2, "需要活体鉴权"),
//    NOT_AUTHORITY(3, "不需要"),
    ;

    private Integer value;
    private String desc;

}

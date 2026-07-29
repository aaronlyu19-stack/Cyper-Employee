package cn.caijiajia.user.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ThirdPartyPlatformEnum {

    WEIXIN("WEIXIN","微信"),
    BAIDU("BAIDU","百度"),
    DOUYIN("DOUYIN","抖音"),
    ALI("ALI","阿里"),
    HW("HW","华为");


    private final String code;
    private final String desc;



}

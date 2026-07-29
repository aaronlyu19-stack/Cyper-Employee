package cn.caijiajia.user.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ThirdPartyPlatformAppTypeEnum {

    APP("APP","移动应用"),
    GZH("GZH","公众号"),
    MINI_APP("MINI_APP","小程序");


    private final String code;
    private final String desc;



}

package cn.caijiajia.user.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ThirdPartyPlatformStatusEnum {

    FOLLOW("TX","关注"),
    UNFOLLOW("BD","未关注"),
    GZH_BIND("GZH_BIND","公众号绑定"),
    GZH_UN_BIND("GZH_UN_BIND","公众号解绑"),
    APP_BIND("APP_BIND","移动应用绑定"),
    APP_UN_BIND("APP_UN_BIND","移动应用解绑"),
    SI_XIN_BIND("SI_XIN_BIND","抖音私信授权绑定"),
    ;


    private final String code;
    private final String desc;



}

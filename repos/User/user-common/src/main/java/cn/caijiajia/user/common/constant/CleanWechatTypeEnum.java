package cn.caijiajia.user.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author gaolong
 * @date 2020/2/27
 */
@Getter
@AllArgsConstructor
public enum CleanWechatTypeEnum {

    FILE("file"),
    UID("uid"),
    OPENID("openid");

    private String desc;

}

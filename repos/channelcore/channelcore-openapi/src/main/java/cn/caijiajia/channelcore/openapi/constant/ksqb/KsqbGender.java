package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 性别
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbGender {
    MALE("男"),
    FEMALE("女"),
    ;

    private String desc;

}

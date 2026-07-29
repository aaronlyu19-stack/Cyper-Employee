package cn.caijiajia.channelcoreapi.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 性别
 * FEMALE：女
 * MALE：男
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum Gender {
    /**
     * 女
     */
    FEMALE("女"),
    /**
     * 男
     */
    MALE("男"),
   ;

    private final String desc;
}

package cn.caijiajia.channelcoreapi.constants.equity;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 渠道权益状态枚举
 * @author xiayu
 * @date 2022/11/4 16:09
 */
@Getter
@AllArgsConstructor
public enum ChangeTypeEnum {

    CLOSED("已关闭"),
    CANCEL("已取消")
    ;
    private String desc;
}

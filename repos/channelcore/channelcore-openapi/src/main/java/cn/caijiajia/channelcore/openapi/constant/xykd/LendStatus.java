package cn.caijiajia.channelcore.openapi.constant.xykd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/6/13 16:55
 */
@Getter
@AllArgsConstructor
public enum LendStatus {
    APPLYING("申请中"),
    SUCCESS("放款成功"),
    FAIL("放款失败【取消、撤销状态】"),
    REFUSE("拒绝"),
    LENDING("放款中"),
    ;

    private String msg;
}

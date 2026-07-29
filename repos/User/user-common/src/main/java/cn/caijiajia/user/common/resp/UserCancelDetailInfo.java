package cn.caijiajia.user.common.resp;

import lombok.*;

import java.util.List;

/**
 * 用户注销详情信息
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserCancelDetailInfo {

    /**
     * 最新uid
     */
    private String newUid;

    /**
     * 最新手机号
     */
    private String newMobile;

    /**
     * 账户状态
     */
    private String newStatus;

    /**
     * 用户是否可用
     * true：可用
     * false：不可用
     * 空：未设置值
     */
    private Boolean newUserAvailable;

    /**
     * 历史uid
     */
    private String historyUid;

    /**
     * 历史手机号
     */
    private String historyMobile;

    /**
     * 历史账户状态
     */
    private String historyStatus;

    /**
     * 用户是否可用
     * true：可用
     * false：不可用
     * 空：未设置值
     */
    private Boolean historyUserAvailable;

    /**
     * 历史注销用户
     */
    private List<UserCancelResp> historyClosedUser;

}

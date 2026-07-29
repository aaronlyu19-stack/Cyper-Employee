package cn.caijiajia.user.common.resp;

import lombok.*;

/**
 * @ClassName UserCancelResp
 * @Description TODO
 * @Author wangzhenbin
 * @Date 2020-07-23 15:34
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserCancelResp {

    private String uid;

    private String mobile;

    private String status;
    /**
     * 用户是否可用
     * true：可用
     * false：不可用
     * 空：未设置值
     */
    private Boolean userAvailable;
}

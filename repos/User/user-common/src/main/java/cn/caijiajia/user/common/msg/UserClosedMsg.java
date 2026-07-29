package cn.caijiajia.user.common.msg;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * UserClosedMsg 用户注销消息
 *
 * @author huangchengkang
 * @date 2022/5/24 11:43
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class UserClosedMsg {
    /**
     * 用户ID
     */
    private String uid;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 注销时间
     */
    private Date closedTime;
    /**
     * 来源
     */
    private String source;
}

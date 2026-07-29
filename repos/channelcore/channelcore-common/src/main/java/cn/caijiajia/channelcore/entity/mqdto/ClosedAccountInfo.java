package cn.caijiajia.channelcore.entity.mqdto;

import lombok.Data;

import java.util.Date;

/**
 * 注销用户
 */
@Data
public class ClosedAccountInfo {
    /**
     * 用户id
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

}

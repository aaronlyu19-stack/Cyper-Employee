package cn.caijiajia.customercenter.base.msg;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 用户注销信息
 *
 * @author 黄昊
 * @date 2024/5/6 4:47 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserCloseMsg {

    /**
     * 用户id
     */
    private String uid;
    /**
     * 用户手机号
     */
    private String mobile;

    /**
     * 场景
     */
    protected String scene;

    /**
     * 流水号，一般为lawId
     */
    protected String bizSerial;

    /**
     * 请求原因
     */
    protected String reason;
    /**
     * 注销时间
     */
    private Date closedTime;

    /**
     * 操作人
     */
    private String operator;

}

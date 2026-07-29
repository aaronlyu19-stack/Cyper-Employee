package cn.caijiajia.user.domain;

import lombok.Data;

import java.util.Date;

/**
 * UserClosedListHistory
 *
 * @author huangchengkang
 * @date 2022/5/24 12:55
 */
@Data
public class UserClosedListHistory {
    /**
     * uid
     */
    private String uid;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 地位
     */
    private String status;
    /**
     * 创建于
     */
    private Date createdAt;
    /**
     * 更新时间：
     */
    private Date updatedAt;
}

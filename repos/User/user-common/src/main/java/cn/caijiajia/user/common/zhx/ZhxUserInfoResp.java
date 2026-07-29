package cn.caijiajia.user.common.zhx;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 用户信息响应
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ZhxUserInfoResp {
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 生成的uid
     */
    private String uid;
    /**
     * 手机号md5值
     */
    private String mobileMd5;
    /**
     * 状态
     */
    private String status;
    /**
     * 注册时间
     */
    private Date registeredAt;
    /**
     * 注销时间
     */
    private Date closedAt;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}

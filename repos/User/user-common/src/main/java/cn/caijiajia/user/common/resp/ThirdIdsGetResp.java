package cn.caijiajia.user.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ThirdIdsGetResp {

    private Long id;

    /**
     * 第三方平台类型
     * TX：腾讯
     *
     * BD：百度
     *
     * ZJ：字节
     *
     * ALI：阿里
     */
    @NotBlank(message = "thirdPartyPlatform can not null")
    private String thirdPartyPlatform;

    /**
     * 应用类型
     * APP：移动应用
     *
     * GZH：公众号
     *
     * MINI_APP：小程序
     */
    @NotBlank(message = "appType can not null")
    private String appType;

    @NotBlank(message = "appId can not null")
    private String appId;

    @NotBlank(message = "openId can not null")
    private String openId;

    @NotBlank(message = "unionId can not null")
    private String unionId;

    /**
     * 还呗uid
     */
    private String uid;

    /**
     * 状态列表
     *
     * FOLLOW：关注
     *
     * UNFOLLOW：未关注
     *
     * GZH_BIND：公众号绑定
     *
     * APP_BIND：移动应用绑定（授权登录）
     */
    private String status;

    /**
     * 第三方的用户信息
     */
    private String userInfo;

    /**
     * 第三方的用户设置
     */
    private String userSetting;

    private Date createdAt;

    private Date updatedAt;


}

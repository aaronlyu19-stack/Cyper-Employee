package cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;

/**
 * 渠道埋点扩展信息
 *
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("渠道埋点扩展信息")
public class ExtendTrackingInfoReq implements Serializable {

    private static final long serialVersionUID = 3475096807717800157L;
    /**
     * 注册时间
     */
    @JSONField(name = "tracking_register_date")
    @ApiModelProperty("注册时间")
    private Long registerDate;
    /**
     * 首次登录时间
     */
    @JSONField(name = "tracking_first_login_date")
    @ApiModelProperty("首次登录时间")
    private Long firstLoginDate;
    /**
     * 日最高登录次数
     */
    @JSONField(name = "tracking_daya_max_login_num")
    @ApiModelProperty("日最高登录次数")
    private Integer dayaMaxLoginNum;
    /**
     * 周最高登录次数
     */
    @JSONField(name = "tracking_week_max_login_num")
    @ApiModelProperty("周最高登录次数")
    private Integer weekMaxLoginNum;
    /**
     * 登录验证方式
     */
    @JSONField(name = "tracking_login_mode")
    @ApiModelProperty("登录验证方式")
    private String loginMode;
    /**
     * 修改手机号时间
     */
    @JSONField(name = "tracking_modify_phone_no_time")
    @ApiModelProperty("修改手机号时间")
    private Long modifyPhoneNoTime;
    /**
     * 修改登录密码时间
     */
    @JSONField(name = "tracking_modify_login_pw_time")
    @ApiModelProperty("修改登录密码时间")
    private Long modifyLoginPwTime;

}

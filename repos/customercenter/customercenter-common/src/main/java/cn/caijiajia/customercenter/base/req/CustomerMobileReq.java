package cn.caijiajia.customercenter.base.req;

import cn.caijiajia.customercenter.base.enums.MobileTypeEnum;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 客户联系方式请求
 *
 * @author 林选伟
 * @date 2024/4/25 17:20
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public class CustomerMobileReq extends BaseReq {

    @Builder
    public CustomerMobileReq(String uid, String customerNo, SceneEnum scene, String bizSerial, String channel,
                             String reason, String mobile, MobileTypeEnum mobileType, Boolean isValid) {
        super(uid, customerNo, scene, bizSerial, channel, reason);
        this.mobile = mobile;
        this.mobileType = mobileType;
        this.isValid = isValid;
    }

    /**
     * 联系方式
     */
    @ApiModelProperty("联系方式")
    private String mobile;
    /**
     * 号码类型:常用手机、单位座机、备用号码、家庭号码、绑卡手机、注册手机
     * 详见：{@link MobileTypeEnum}
     */
    @NotNull(message = "联系方式类型不能为空")
    @ApiModelProperty("联系方式类型MobileTypeEnum：常用手机、单位座机、备用号码、家庭号码、绑卡手机、注册手机")
    private MobileTypeEnum mobileType;
    /**
     * 号码是否有效，例如是否能正常触达, 默认有效
     */
    @ApiModelProperty("号码是否有效，例如是否能正常触达")
    private Boolean isValid = true;
}

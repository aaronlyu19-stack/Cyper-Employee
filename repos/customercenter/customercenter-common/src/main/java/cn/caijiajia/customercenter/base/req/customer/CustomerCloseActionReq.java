package cn.caijiajia.customercenter.base.req.customer;

import cn.caijiajia.customercenter.base.enums.SceneEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 功能描述：小贷中禾信注销执行接口请求
 *
 * @author 刘豪
 * @date 2024/12/10 14:25
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerCloseActionReq {

    /**
     * 用户ID
     */
    @NotBlank(message = "uid不能为空")
    @ApiModelProperty("uid")
    protected String uid;


    /**
     * 创建客户的场景，主营进件、主营重申、渠道进件等
     * 详见：{@link SceneEnum}
     */
    @ApiModelProperty("场景")
    protected SceneEnum scene;

    /**
     * 流水号，一般为lawId
     */
    @NotBlank(message = "流水号不能为空")
    @ApiModelProperty("流水号")
    protected String bizSerial;

    /**
     * 渠道:r_c
     */
    @NotBlank(message = "渠道不能为空")
    @ApiModelProperty("渠道")
    protected String channel;

    /**
     * 请求原因
     */
    @ApiModelProperty("请求原因，如：补身份证、补婚姻、补学历、补收入、补联系人、补地址、补房产、补车辆、补工作、补保险、补工作单位、补公司、补公积金、注销、管制")
    protected String reason = "同步个人信息";
}

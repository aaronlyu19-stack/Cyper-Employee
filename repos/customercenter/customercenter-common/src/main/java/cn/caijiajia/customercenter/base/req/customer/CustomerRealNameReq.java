package cn.caijiajia.customercenter.base.req.customer;

import cn.caijiajia.customercenter.base.enums.CustomerRealnameStatus;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.req.BaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 客户基本信息，一级和二级信息
 *
 * @author 林选伟
 * @date 2024/4/25 17:20
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CustomerRealNameReq extends BaseReq {

    public CustomerRealNameReq() {
    }

    @Builder
    public CustomerRealNameReq(String uid, String customerNo, SceneEnum scene, String bizSerial,
                               String channel, String reason, CustomerRealnameStatus realnameStatus, Date realnameTime) {
        super(uid, customerNo, scene, bizSerial, channel, reason);
        this.realnameStatus = realnameStatus;
        this.realnameTime = realnameTime;
    }

    /**
     * 实名时间
     */
    @ApiModelProperty("实名状态")
    @NotNull(message = "实名状态不能为空")
    private CustomerRealnameStatus realnameStatus;

    /**
     * 实名时间
     */
    @ApiModelProperty("实名时间")
    private Date realnameTime;

}
package cn.caijiajia.customercenter.base.req.customer;

import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.req.BaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 客户状态
 *
 * @author 林选伟
 * @date 2024/4/25 17:20
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CustomerStatusReq extends BaseReq {

    public CustomerStatusReq() {
    }

    @Builder
    public CustomerStatusReq(String uid, String customerNo, SceneEnum scene, String bizSerial, String channel, String reason, String operator) {
        super(uid, customerNo, scene, bizSerial, channel, reason);
        this.operator = operator;
    }

    /**
     * 操作人
     */
    @ApiModelProperty("操作人")
    private String operator;

}

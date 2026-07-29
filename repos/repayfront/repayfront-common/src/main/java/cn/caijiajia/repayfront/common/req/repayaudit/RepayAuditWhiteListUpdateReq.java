package cn.caijiajia.repayfront.common.req.repayaudit;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2020/2/28
 */
@Data
public class RepayAuditWhiteListUpdateReq {

    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 是否包含在白名单中
     */
    @NotNull(message = "contained 不能为空")
    private Boolean contained;

    /**
     * 白名单添加人
     */
    private String operator;

    /**
     * 白名单类型，支付宝支付白名单需求新增该字段，复用原接口，默认为提前结清白名单
     * UID_WHITE_LIST, 提前结清UID白名单
     * ALIPAY_UID_WHITE_LIST, 支付宝支付UID白名单
     */
    @ApiModelProperty("白名单类型,不传默认为提前结清白名单,只支持UID_WHITE_LIST、ALIPAY_UID_WHITE_LIST")
    private String whiteType;
}

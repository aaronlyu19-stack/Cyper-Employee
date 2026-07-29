package cn.caijiajia.channelcoreapi.api.controller.zhx.bean;

import cn.caijiajia.channelcoreapi.api.controller.BaseReq;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;

/**
 * <pre>
 * 提审请求结果
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ZhxCreditSyncReq extends BaseReq {
    private static final long serialVersionUID = -2898423500766258985L;

    /**
     * 申请流水号
     */
    @NotEmpty(message = "申请流水号不能为空")
    private String applySerial;

    /**
     * 放款状态
     */
    @ApiModelProperty("审核状态")
    private ZhxCreditStatus status;

    /**
     * 资金包
     */
    @ApiModelProperty(value = "资金包")
    @NotEmpty(message = "资金包不能为空")
    private String assetId;

    /**
     * 产品码
     */
    @ApiModelProperty(value = "资金包")
    private String productCd;


}

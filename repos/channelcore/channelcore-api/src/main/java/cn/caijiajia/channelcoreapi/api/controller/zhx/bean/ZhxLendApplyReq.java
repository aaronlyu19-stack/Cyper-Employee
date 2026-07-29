package cn.caijiajia.channelcoreapi.api.controller.zhx.bean;

import cn.caijiajia.channelcoreapi.api.controller.BaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 担保提审请求参数
 *
 * @author liuchenglong
 * @date 2025-02-14 16:34
 */
@Getter
@Setter
@Accessors(chain = true)
public class ZhxLendApplyReq extends BaseReq {

    private static final long serialVersionUID = -3335141465732190705L;

    /**
     * 提审流水号
     */
    @NotBlank(message = "提审流水号不能为空")
    private String applySerial;

    @ApiModelProperty("资信场景，透传字段")
    private String creditType;

    /**
     * 提审授信信息
     */
    @NotNull(message = "提审授信信息不能为空")
    @Valid
    private ZhxCreditApplyVo creditApplyInfo;

    /**
     * 提审借款信息
     */
    @NotNull(message = "提审借款信息不能为空")
    @Valid
    private ZhxLendApplyVo lendApplyInfo;


}

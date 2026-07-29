package cn.caijiajia.payment.domain.bo.manage.req;

import cn.caijiajia.payment.domain.bo.manage.mgr.PayChannelFieldBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * Created by zengxiaojie on 2019/6/19.
 */
@Data
@ApiModel(description = "商户号新增、修改提交")
public class SubmitMerchantIdInfoReq {

    /**
     * 操作类型 ADD、 UPDATE
     */
    @ApiModelProperty("操作类型 ADD、UPDATE")
    @NotNull(message = "操作类型不能为空")
    private String operateType;

    /**
     * 渠道编码
     */
    @ApiModelProperty("渠道编码")
    @NotNull(message = "渠道编码不能为空")
    private String payChannel;

    /**
     * 商户号
     */
    @ApiModelProperty("商户号")
    @NotNull(message = "商户号不能为空")
    private String merchantId;

    /**
     * 商户名称
     */
    @ApiModelProperty("商户名称")
    @NotNull(message = "商户名称不能为空")
    private String merchantName;

    /**
     * 渠道编码
     */
    @ApiModelProperty("商户描述")
    private String merchantDesc;

    /**
     * 支持分账
     */
    @ApiModelProperty("支持分账")
    private Boolean supportShare = false;

    /**
     * 账户信息
     */
    @ApiModelProperty("账户信息")
    @Valid
    private Map<String, PayChannelFieldBo> merchantConfigMap;

    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    private String createdBy;

    /**
     * 修改人
     */
    @ApiModelProperty("修改人")
    @NotNull(message = "修改人不能为空")
    private String updatedBy;

}

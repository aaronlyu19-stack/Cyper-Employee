package cn.caijiajia.payment.domain.bo.manage.req;

import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import cn.caijiajia.payment.common.req.MulShareInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by zengxiaojie on 2019/6/19.
 */
@ApiModel(description = "新增修改业务编码")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaveBizCodeConfigReq {


    /**
     * 操作类型 ADD、 UPDATE
     */
    @NotBlank
    @ApiModelProperty("操作类型 ADD、UPDATE")
    private String operateType;

    /**
     * 业务编码
     */
    @ApiModelProperty("业务编码")
    @NotBlank(message = "业务编码不能为空")
    private String bizCode;

    /**
     * 业务名称
     */
    @ApiModelProperty("业务名称")
    @NotBlank(message = "业务名称不能为空")
    private String bizName;

    /**
     * 业务描述
     */
    @ApiModelProperty("业务描述")
    private String bizDesc;

    /**
     * 创建者
     */
    @NotBlank
    @ApiModelProperty("创建人")
    private String createdBy;
    /**
     * 更新者
     */
    @NotBlank
    @ApiModelProperty("修改人")
    private String updatedBy;

    /**
     * 渠道类型和业务类型和商户号
     */
    @ApiModelProperty("渠道类型和业务类型和商户号")
    @Valid
    private List<PayChannelAndBizTypeAndMerchant> payChannelAndBizTypeAndMerchants;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(description = "渠道对应的业务类型和商户号")
    public static class PayChannelAndBizTypeAndMerchant {

        /**
         * 渠道
         */
        @NotBlank(message = "渠道不能为空")
        private String payChannel;

        /**
         * 业务类型和商户号
         */
        @Valid
        private List<BizTypeAndMerchant> bizTypeAndMerchants;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(description = "业务类型和商户号")
    public static class BizTypeAndMerchant {

        /**
         * 业务类型
         */
        @NotNull(message = "业务类型不能为空")
        private String channelBizType;

        /**
         * 非分账模式对应的商户号
         */
        private String merchantId;

        /**
         * 分账模式对应的商户信息
         */
        private List<MulShareInfo> mulShareInfos;

    }
}

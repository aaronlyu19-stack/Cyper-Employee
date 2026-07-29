package cn.caijiajia.payment.common.resp;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;


@Data
@ApiModel(value = "支付策略码返回结构体")
@AllArgsConstructor
@NoArgsConstructor
public class BizCodeResp {

    /**
     * 业务编码
     */
    @ApiModelProperty("业务编码")
    private String bizCode;

    /**
     * 业务名称
     */
    @ApiModelProperty("业务名称")
    private String bizName;

    /**
     * 支付渠道名称
     */
    @ApiModelProperty("支付渠道名称逗号分割")
    public String payChannelNames;

    @ApiModelProperty(value = "描述信息",notes = "不能超过100个字符")
    @Length(message = "描述信息不能超过100个字符",max = 100)
    private String bizDesc;

    /**
     * 创建者
     */
    @NotBlank(message = "createdBy 不能为空")
    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新人")
    private String updatedBy;

    @ApiModelProperty(value = "备注信息",notes = "不能超过500个字符")
    @Length(message = "备注信息不能超过500个字符",max = 500)
    @NotBlank(message = "createdBy 不能为空")
    private String remark;

    /**
     * 渠道类型和业务类型和商户号
     */
    @ApiModelProperty("支付策略下渠道配置信息列表")
    @Valid
    @NotNull(message = "payChannelList不能为空")
    private List<PayChannel> payChannelList;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(description = "支付策略下渠道配置信息")
    public static class PayChannel {

        @ApiModelProperty(value = "记录id")
        @JsonSerialize(using = ToStringSerializer.class)
        private Long id;
        /**
         * 渠道
         */
        @NotBlank(message = "payChannel不能为空")
        @ApiModelProperty(value = "渠道编码")
        private PayChannelEnum payChannel;

        @ApiModelProperty(value = "渠道编码名称")
        private String payChannelName;

        @NotBlank(message = "merchantId不能为空")
        @ApiModelProperty(value = "商户号id")
        private String merchantId;
        /**
         * 渠道
         */
        @NotNull(message = "channelBizType不能为空")
        @ApiModelProperty(value = "功能类型")
        private BizTypeEnum channelBizType;

        @ApiModelProperty(value = "功能类型中文")
        private String channelBizTypeZh;

        @ApiModelProperty(value = "是否分账")
        private Boolean shareMerch;

        @ApiModelProperty(value = "分账商户号信息")
        private ShareMerchInfos shareMerchInfos;

        @ApiModelProperty(value = "是否联合付款")
        private Boolean jointMerch;

        @ApiModelProperty(value = "状态",notes = "默认值 false")
        private boolean enabled;

        @ApiModelProperty(value = "商户号主体")
        private String merchantSubject;

        @ApiModelProperty(value = "商户号主体中文")
        private String merchantSubjectZh;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(description = "分账商户信息")
    public static class ShareMerchInfo {
        /**
         * 分账业务类型，资方、三方、还呗
         * 参考: {@link cn.caijiajia.payment.common.constant.ShareCodeEnum}
         */
        @ApiModelProperty(value = "分账商户类型,只支持三种类型资方(BANK)、三方(THIRD_PARTY)、还呗(HUAN_BAI)")
        private String shareCode;

        /**
         * 分账商户号
         */
        @ApiModelProperty(value = "分账商户号id")
        private String merchantId;
    }


    /**
     * 用来适配以前的结构
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShareMerchInfos {
        /**
         * 多方分账商户信息
         */
        private List<ShareMerchInfo> mulShareInfos;

        /**
         * 联合付款付款方商户号配置信息
         */
        private List<JointMerchPayConfigInfo> jointMerchPayConfigInfoList;
    }

    /**
     * 联合付款付款方商户号配置信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(description = "联合付款付款方商户号配置信息")
    public static class JointMerchPayConfigInfo {
        /**
         * 付款方，组合代付场景必填
         * 参考: {@link cn.caijiajia.payment.common.constant.JointMerchPayPartyCodeEnum}
         */
        private String merchPayPartyCodeEnum;

        /**
         * 付款商户号
         */
        private String merchantId;
    }

}

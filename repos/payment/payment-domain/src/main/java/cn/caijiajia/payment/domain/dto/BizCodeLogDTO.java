package cn.caijiajia.payment.domain.dto;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.req.JointMerchPayConfigInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BizCodeLogDTO {

    private Long id;

    @ApiModelProperty(value = "支付策略码")
    @NotBlank(message = "bizCode不能为空")
    private String bizCode;

    @ApiModelProperty(value = "配置对象")
    @NotBlank(message = "bizName不能为空")
    private String bizName;

    @ApiModelProperty(value = "描述信息",notes = "不能超过100个字符")
    @Length(message = "描述信息不能超过100个字符",max = 100)
    private String bizDesc;

    @ApiModelProperty(value = "备注信息",notes = "不能超过500个字符")
    @Length(message = "备注信息不能超过500个字符",max = 500)
    @NotBlank(message = "createdBy 不能为空")
    private String remark;

    private String extend;


    /**
     * 渠道
     */
    @NotNull(message = "payChannel不能为空")
    @ApiModelProperty(value = "渠道编码")
    private PayChannelEnum payChannel;

    @NotBlank(message = "merchantId不能为空")
    @ApiModelProperty(value = "商户号id")
    private String merchantId;

    private String merchantName;
    /**
     * 渠道
     */
    @NotNull(message = "channelBizType不能为空")
    @ApiModelProperty(value = "功能类型")
    private BizTypeEnum channelBizType;

    @ApiModelProperty(value = "是否分账",notes = "默认false")
    private Boolean shareMerch;

    @ApiModelProperty(value = "是否联合付款", notes = "默认false")
    private Boolean jointMerch;

    @ApiModelProperty(value = "分账商户号信息")
    private ShareMerchInfos shareMerchInfos;

    @ApiModelProperty(value = "状态",notes = "默认值 false")
    private boolean enabled;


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





}

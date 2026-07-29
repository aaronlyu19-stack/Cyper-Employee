package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.util.Date;
import java.util.List;

/**
 * 代扣预提交
 *
 * @date 2021-08-31 10:29
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GetUserPayToolInfoOutput {

    @ApiModelProperty("扣款渠道信息")
    private List<PayChannelInfo> payChannelInfoList;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @ApiModel("扣款渠道信息")
    public static class PayChannelInfo {

        @ApiModelProperty("优先级序号，数字越小优先级越高")
        private int orderNum;

        /**
         * {@link cn.caijiajia.payment.common.constant.ThirdPartyChannel}
         */
        @ApiModelProperty(value = "扣款渠道编码", example = "ALLINCONTRACTPAY, 枚举见 {@link cn.caijiajia.payment.common.constant.ThirdPartyChannel}")
        private ThirdPartyChannel payChannelCode;

        @ApiModelProperty("商户号")
        private String merchId;

        @ApiModelProperty("扣款服务费")
        private int fee;

        @ApiModelProperty("协议签约信息")
        private SignContractInfo signContractInfo;

        @ApiModelProperty("用户信息")
        private UserInfo userInfo;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @ApiModel("协议签约信息")
    public static class SignContractInfo {
        @ApiModelProperty("签约协议号")
        private String contractNo;

        @ApiModelProperty("协议签约时间")
        private Date signContractAt;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @ApiModel("用户信息")
    public static class UserInfo {

        @ApiModelProperty("用户姓名")
        private String name;

        @ApiModelProperty("手机号")
        private String mobile;

        @NotBlank(message = "certificateNo 不能为空")
        private String certificateNo;

        private String certificateType;
    }
}

package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 静默绑卡请求对象
 * @description: 静默绑卡请求对象
 * @author: wuqingwu
 * @create: 2024/08/11 16:22
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoCodeBindCardReq {

    @ApiModelProperty("申请流水号,每次请求唯一")
    @NotBlank(message = "申请流水号不能为空")
    private String bizSerial;

    @NotBlank(message = "uid 不能为空")
    @ApiModelProperty("uid")
    private String uid;

    @NotBlank(message = "用户姓名不能为空")
    @ApiModelProperty("用户姓名")
    private String userName;

    @ApiModelProperty("手机号码")
    @NotBlank(message = "手机号不能为空")
    private String bankMobile;

    @NotBlank(message = "卡号不能为空")
    @ApiModelProperty("卡号")
    private String cardNo;

    @NotNull(message = "卡类型不能为空")
    @ApiModelProperty("卡类型")
    private CardTypeEnum cardType;

    @ApiModelProperty("是否进行四要素校验，默认校验")
    private Boolean needCheckFourElement = Boolean.TRUE;

    @NotBlank(message = "身份证不能为空")
    @ApiModelProperty("身份证号")
    private String certificateNo;

    @NotBlank(message = "所属渠道不能为空")
    @ApiModelProperty("所属渠道,必须为cn.caijiajia.card.common.constant.Function类内值")
    private String cardChannel;

    @ApiModelProperty("协议信息")
    private List<NoCodeBindCardReq.ContractInfo> contractInfoList;

    /**
     * 协议信息
     */
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    public static class ContractInfo {

        @NotBlank(message = "共享资方不能为空")
        private String shareFund;

        /**
         * 银行名称
         */
        private String bankName;


        @NotBlank(message = "协议号不能为空")
        private String contractNo;

        @NotNull(message = "签约渠道不能为空")
        private ThirdPartyChannel thirdPartyChannel;

        /**
         * 是否需要根据四要素信息从渠道方查询协议信息并校验协议号是否一致，若不一致则以支付渠道为准，如果支付渠道返回协议号为空则认为协议号无效
         * false: 不需要同步
         * true: 同步
         */
        @ApiModelProperty("是否需到渠道校验协议号")
        private boolean needCheckContractNo = false;

        @ApiModelProperty("所属商户号")
        private String merchId;
    }

}

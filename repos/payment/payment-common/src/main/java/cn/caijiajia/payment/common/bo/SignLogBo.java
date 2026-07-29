package cn.caijiajia.payment.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 后期待统一外部使用，待废弃
 *
 * @author wuxiaoxing
 * @date 2019-05-08 15:08
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Deprecated
@ApiModel(value = "签约记录")
public class SignLogBo {

    @ApiModelProperty(value = "用户姓名")
    private String userName;

    @ApiModelProperty(value = "证件类型",example = "ID_CARD")
    private String certificateType;

    @ApiModelProperty(value = "证件号码")
    private String certificateNo;

    @ApiModelProperty(value = "手机号")
    private String mobile;

    @ApiModelProperty(value = "银行卡号")
    private String cardNo;

    @ApiModelProperty(value = "发卡行code")
    private String bankCode;

    @ApiModelProperty(value = "银行名称")
    private String bankName;

    @ApiModelProperty(value = "卡类型",example = "DEBIT")
    private String cardType;

    @ApiModelProperty(value = "卡片验证结果",example = "SUCCESS")
    private String status;

    @ApiModelProperty(value = "数禾标准code")
    private Integer hbCode;

    @ApiModelProperty(value = "验卡详细信息")
    private String thirdPartyResult;

    @ApiModelProperty(value = "验卡渠道")
    private String thirdPartyChannel;

    @ApiModelProperty(value = "请求外部渠道的流水号")
    private String thirdPartyMerchSerial;

    @ApiModelProperty(value = "是否通过撞库方式获取协议号")
    private Boolean silentSignFlag;

    @ApiModelProperty(value = "绑卡类型")
    private String bindType;

    @ApiModelProperty(value = "协议号")
    private String contractNo;

    @ApiModelProperty(value = "签约商户号")
    private String merchId;

    @ApiModelProperty(value = "验卡时间")
    private Date updatedAt;
}

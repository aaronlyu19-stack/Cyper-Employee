package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import cn.caijiajia.paymentengine.common.request.base.BasePagingReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

/**
 * @description: 卡交易查询请求参数
 * @author: wuqingwu
 * @create: 2021/11/02 16:09
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@ApiModel(description = "卡交易记录查询请求")
public class CardTransReq extends BasePagingReq {
    @ApiModelProperty("uid")
    @NotBlank(message = "uid 不能为空")
    private String uid;

    @ApiModelProperty("签约申请流水号")
    private String bizSerial;

    @ApiModelProperty("签约受理流水号")
    private String transSerial;

    @ApiModelProperty("卡ID")
    private String cardId;

    @ApiModelProperty("卡号")
    private String cardNo;

    @ApiModelProperty("所属渠道")
    private String cardChannel;

    @ApiModelProperty("资方")
    private String assetBank;

    @ApiModelProperty("资金包")
    private String assetId;

    @ApiModelProperty("交易类型")
    private TransTypeEnum transType;

    @ApiModelProperty("子交易类型")
    private List<SignCardTypeEnum> subTransTypeList;

    @ApiModelProperty("绑卡渠道")
    private List<PayChannelEnum> payChannelList;

    @ApiModelProperty("交易状态")
    private TransStatus transStatus;

    @ApiModelProperty("扩展信息")
    private Map<String,Object> reqExtInfo;

}

package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.paymentengine.common.enums.*;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/16 16:43
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OneClickBindCardResultResp extends BaseResp {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("签约申请流水号")
    private String bizSerial;

    @ApiModelProperty("签约处理流水号")
    private String transSerial;

    /**
     * {@link SceneCodeEnum}
     */
    @ApiModelProperty("场景类型 参考SceneCodeEnum")
    private String sceneCode;

    @ApiModelProperty("子交易类型")
    private String subSceneCode;

    /**
     * {@link TransTypeEnum}
     */
    @ApiModelProperty("交易类型 参考TransTypeEnum")
    private String transType;

    /**
     * {@link SignCardTypeEnum}
     */
    @ApiModelProperty("绑卡类型 参考SignCardTypeEnum")
    private String subTransType;

    /**
     * {@link CardTypeEnum}
     */
    @ApiModelProperty("银行卡类型 参考CardTypeEnum")
    private String cardType;

    /**
     * {@link PayChannelEnum}
     */
    @ApiModelProperty("绑卡途径 参考PayChannelEnum")
    private String payChannel;

    @ApiModelProperty("发卡行Code")
    private String bankCode;

    @ApiModelProperty("银行卡号")
    private String cardNo;

    @ApiModelProperty("银行名称")
    private String bankName;

    @ApiModelProperty("银行预留手机号")
    private String bankMobile;

    @ApiModelProperty("协议号")
    private String contractNo;

    @ApiModelProperty("渠道方流水号")
    private String outerOrderNo;

    @ApiModelProperty("状态")
    private String transStatus;

    @ApiModelProperty("状态描述")
    private String statusDesc;

    @ApiModelProperty("请求来源")
    private String requestSource;

    @ApiModelProperty("用户姓名")
    private String userName;

    @ApiModelProperty("证件类型")
    private String certificateType;

    @ApiModelProperty("证件编号")
    private String certificateNo;

    @ApiModelProperty("渠道")
    private String transChannel;

    @ApiModelProperty("卡id")
    private String cardId;

    @ApiModelProperty("提交时间")
    private Date submitAt;

    @ApiModelProperty("完成时间")
    private Date finishedAt;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("最后更新时间")
    private Date updatedAt;

    @ApiModelProperty("扩展信息")
    private Map<String,Object> resExtInfo;
}

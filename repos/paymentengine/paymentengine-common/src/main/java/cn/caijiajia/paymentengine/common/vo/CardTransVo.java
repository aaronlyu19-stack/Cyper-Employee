package cn.caijiajia.paymentengine.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/02 16:28
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardTransVo {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("签约申请流水号")
    private String bizSerial;

    @ApiModelProperty("签约处理流水号")
    private String transSerial;

    @ApiModelProperty("签约渠道 参考TransChannelEnum")
    private String transChannel;

    @ApiModelProperty("场景类型 参考SceneCodeEnum")
    private String sceneCode;

    @ApiModelProperty("子交易类型")
    private String subSceneCode;

    @ApiModelProperty("交易类型 参考TransTypeEnum")
    private String transType;

    @ApiModelProperty("绑卡类型 参考SignCardTypeEnum")
    private String subTransType;

    @ApiModelProperty("银行卡类型 参考CardTypeEnum")
    private String cardType;

    @ApiModelProperty("绑卡途径 参考PayChannelEnum")
    private String payChannel;

    @ApiModelProperty("卡id")
    private String cardId;

    @ApiModelProperty("用户名")
    private String userName;

    @ApiModelProperty("资方")
    private String assetBank;

    @ApiModelProperty("资金包")
    private String assetId;

    @ApiModelProperty("卡所属渠道")
    private String systemNo;

    @ApiModelProperty("业务类型")
    private String busiType;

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

    @ApiModelProperty("持卡人证件类型 参考CertificateType")
    private String certificateType;

    @ApiModelProperty("持卡人证件浩")
    private String certificateNo;

    @ApiModelProperty("卡系统绑卡流水号")
    private String bindSerial;

    @ApiModelProperty("请求来源")
    private String requestSource;

    @ApiModelProperty("hbCode")
    private Integer hbCode;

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

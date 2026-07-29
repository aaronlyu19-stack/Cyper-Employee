package cn.caijiajia.customercenter.base.resp;

import cn.caijiajia.customercenter.base.enums.CardEventType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 客户事件
 * (如果需要最新消息，原则上从客户中心接口查询)
 *
 * @author 付晓飞
 * @date 2024/12/12 10:47
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardEventDto {

    /**
     * 用户uid
     */
    @ApiModelProperty("用户id")
    private String uid;

    /**
     * 客户号
     */
    @ApiModelProperty("客户号")
    private String customerNo;

    /**
     * 事件时间
     */
    @ApiModelProperty("事件时间")
    private Date eventTime;

    /**
     * 事件流水号
     */
    @ApiModelProperty("事件流水号")
    private String eventSerial;

    /**
     * 事件类型
     */
    @ApiModelProperty("事件类型")
    private CardEventType eventType;

    /**
     * 卡id
     */
    @ApiModelProperty("卡id")
    private String cardId;

    /**
     * 卡号
     */
    @ApiModelProperty("卡号")
    private String cardNo;

    /**
     * 绑定渠道
     */
    @ApiModelProperty("绑定渠道")
    private String bindChannel;

    /**
     * 手机号
     */
    @ApiModelProperty("手机号")
    private String mobile;

}
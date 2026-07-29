package cn.caijiajia.channelcore.components.domain.lend;

import cn.caijiajia.channelcore.constants.enums.ApplyResultEnum;
import cn.caijiajia.channelcore.constants.enums.LendStatus;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 功能描述：申请相应参数
 *
 * @author 夏宇
 * @date 2024/8/5 16:35
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("申请响应")
public class LendApplyResp {


    private ChannelBusinessErrorEnum errorEnum;

    private String errorMessage;
    /**
     * 订单号
     */
    @ApiModelProperty(value = "订单号")
    private String orderNo;

    /**
     * bizSerial
     */
    @ApiModelProperty(value = "流水号")
    private String bizSerial;

    /**
     * 放款状态
     */
    @ApiModelProperty(value = "放款状态")
    private LendSubmitStatusEnum lendSubmitStatusEnum;

    @ApiModelProperty("放款成功时间")
    private Date loanSuccessTime;

    /**
     * 放款卡id
     */
    @ApiModelProperty("放款卡id")
    private String lendCardId;

}

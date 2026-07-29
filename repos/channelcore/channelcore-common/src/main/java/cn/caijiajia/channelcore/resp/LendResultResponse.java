package cn.caijiajia.channelcore.resp;

import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.constants.enums.TradeModel;
import cn.caijiajia.channelcore.vo.SubStageOrderInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description: 放款结果
 * @Date:Create: in 2024/8/12 19:23
 */
@NoArgsConstructor
@Getter
@Setter
public class LendResultResponse extends BaseResp {

    @ApiModelProperty("借款流水号")
    private String lendSerial;

    @ApiModelProperty("交易模式,假小贷；正常放款")
    private TradeModel tradeModel;

    @ApiModelProperty(value = "业务类型：CASH， DCP")
    private String bizType;

    @ApiModelProperty("小贷uid")
    private String uid;

    @ApiModelProperty("渠道")
    private String channel;

    @ApiModelProperty("小贷订单号")
    private String orderNo;

    @ApiModelProperty("订单状态")
    private String lendStatus;

    @ApiModelProperty("放款时间")
    private Date lentTime;

    @ApiModelProperty("子订单信息")
    private List<SubStageOrderInfo> stageOrderInfoList;

    @ApiModelProperty("是否联合贷")
    private Indicator jointLoan;

    /**
     * 放款方
     */
    @ApiModelProperty(value = "资方")
    private String assetBank;

    /**
     * 放款产品
     */
    @ApiModelProperty(value = "资金包")
    private String assetId;
}

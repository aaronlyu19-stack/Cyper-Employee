package cn.caijiajia.channelcore.resp;

import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.vo.DeductBillVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 还款提交响应
 *
 * @author gengzhuozhuo
 */
@Getter
@Setter
public class RepayResultResponse extends BaseResp {

    @ApiModelProperty("还款状态")
    private String repayStatus;

    @ApiModelProperty("还款成功金额")
    private Integer repaySuccessAmount;

    @ApiModelProperty("业务流水号")
    private String bizSerial;


    @ApiModelProperty("扣款信息")
    private DeductBillVo deductBillInfo;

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

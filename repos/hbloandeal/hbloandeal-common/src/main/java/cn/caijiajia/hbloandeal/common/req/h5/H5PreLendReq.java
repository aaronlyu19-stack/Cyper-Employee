package cn.caijiajia.hbloandeal.common.req.h5;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * h5借款预提交接口请求参数
 *
 * @author hh～～
 * @date 2022/2/28 下午5:25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5PreLendReq extends H5BaseReq {

    @ApiModelProperty("借款金额")
    private Integer lendAmount;

    @ApiModelProperty("借款期数")
    private Integer stage;

    @ApiModelProperty("还款方式")
    private String repayWay;

    @ApiModelProperty("首次还款日")
    private String firstRepayDay;

    @ApiModelProperty("日利率")
    private String dayRate;

    @ApiModelProperty("年利率")
    private String yearRate;

    @ApiModelProperty("总利息")
    private String totalFee;

    @ApiModelProperty("银行名称")
    private String bankName;

    @ApiModelProperty("卡号后四位")
    private String shortCardNo;

    @ApiModelProperty("还款开始时间")
    private String repayStartTime;

    @ApiModelProperty("还款截止时间")
    private String repayEndTime;

    @ApiModelProperty("收款卡id")
    private String lendCardId;

    @ApiModelProperty("同意人行协议")
    private Boolean agreePbcAgreement;

    @ApiModelProperty("借款用途")
    private String lendPurpose;

}

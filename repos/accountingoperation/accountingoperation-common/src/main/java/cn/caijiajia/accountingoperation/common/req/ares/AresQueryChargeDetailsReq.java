package cn.caijiajia.accountingoperation.common.req.ares;

import cn.caijiajia.accountingoperation.common.req.BasePagingReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 挂销账明细查询请求
 *
 * @author: wuqingwu
 * @create: 2025/09/19 15:48
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AresQueryChargeDetailsReq extends BasePagingReq {

    /*
     * 转账开始日期
     * */
    @ApiModelProperty("转账开始日期 yyyyMMdd")
    private String transDateStart;
    /*
     * 转账结束日期
     * */
    @ApiModelProperty("转账结束日期 yyyyMMdd")
    private String transDateEnd;
    /*
     * 挂账开始日期
     * */
    @ApiModelProperty("挂账开始日期 yyyyMMdd")
    private String chargeUpDateStart;
    /*
     * 挂账结束日期
     * */
    @ApiModelProperty("挂账结束日期 yyyyMMdd")
    private String chargeUpDateEnd;
    /*
     * 销账开始日期
     * */
    @ApiModelProperty("销账开始日期 yyyyMMdd")
    private String chargeOffDateStart;
    /*
     * 销账结束日期
     * */
    @ApiModelProperty("销账结束日期 yyyyMMdd")
    private String chargeOffDateEnd;



    /*
     * 银行流水号
     * */
    @ApiModelProperty("银行流水号")
    private String bankSerial;
    /*
     * 付方名称
     * */
    @ApiModelProperty("付方名称")
    private String paymentName;
    /*
     * 付方账号
     * */
    @ApiModelProperty("付方账号")
    private String paymentAccount;
    /*
     * 摘要
     * */
    @ApiModelProperty("摘要")
    private String abstr;
    /**
     * 备注
     */
    @ApiModelProperty("流水备注")
    private String matchRemark;

    /**
     * 用户标识
     */
    @ApiModelProperty("用户标识")
    private String uid;


    /*
     * 转账金额
     * */
    @ApiModelProperty("转账金额最小金额")
    private Integer transMinAmount;
    @ApiModelProperty("转账金额最大金额")
    private Integer transMaxAmount;

}

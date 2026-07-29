package cn.caijiajia.payment.common.resp.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "账户回执单信息")
public class ElectronicBillInfoResp {

    /**
     * 银行流水号
     */
    @ApiModelProperty(value = "银行流水号")
    private String bankSerialNumber;

    /**
     * 银行交易日期
     */
    @ApiModelProperty(value = "银行交易日期")
    private Date bankTransactionDate;

    /**
     * 借贷类型
     */
    @ApiModelProperty(value = "借贷类型", example = "[{\"code\":\"BORROW\",\"message\":\"借币\"},{\"code\":\"LOAN\",\"message\":\"贷\"}]")
    private String loanType;

    /**
     * 发生额
     */
    @ApiModelProperty(value = "发生额")
    private long incurredAmount;


    /**
     * 用途
     */
    @ApiModelProperty(value = "用途")
    private String purpose;

    /**
     * 摘要
     */
    @ApiModelProperty(value = "摘要")
    private String digest;

    /**
     * 对方账号
     */
    @ApiModelProperty(value = "对方账号")
    private String oppositeAccount;

    /**
     * 对方户名
     */
    @ApiModelProperty(value = "对方户名")
    private String oppositeName;

    /**
     * 对方开户行
     */
    @ApiModelProperty(value = "对方开户行")
    private String oppositeOpeningBank;

    /**
     * 校验码
     */
    @ApiModelProperty(value = "校验码")
    private String checkCode;

    /**
     * 回单编号
     */
    @ApiModelProperty(value = "回单编号")
    private String printInstanceNumber;

    /**
     * 业务参考号
     */
    @ApiModelProperty(value = "业务参考号")
    private String settleBusinessReferenceCode;

    /**
     * 回单文件下载地址
     */
    @ApiModelProperty(value = "回单文件下载地址")
    private String bucketFileUrl;

    /**
     * 回单文件名称
     */
    @ApiModelProperty(value = "回单文件名称")
    private String bucketFileName;

    @ApiModelProperty(value = "币种")
    private String currency;

}

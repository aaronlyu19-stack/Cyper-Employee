package cn.caijiajia.payment.common.resp.account;

import io.swagger.annotations.ApiModelProperty;
import java.util.Date;
import lombok.Data;

/**
 * ElectronicBillInnerPathInfoResp
 *
 * @author Chongming Zhou
 */
@Data
public class ElectronicBillInnerPathInfoResp {

    /**
     * 回单编号
     */
    @ApiModelProperty(value = "回单编号")
    private String printInstanceNumber;

    /**
     * 银行交易日期
     */
    @ApiModelProperty(value = "银行交易日期")
    private Date bankTransactionDate;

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
     * 业务参考号
     */
    @ApiModelProperty(value = "业务参考号")
    private String settleBusinessReferenceCode;

    /**
     * 内部存储桶
     */
    private String innerBucket;

    /**
     * 内部文件路径（含文件名）
     */
    private String innerFilePath;

}

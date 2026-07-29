package cn.caijiajia.channelcore.req;

import cn.caijiajia.channelcore.constants.enums.DeductWayEnum;
import cn.caijiajia.channelcore.vo.PayContractInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeductBillInfo {

    /**
     * 扣款方式
     */
    @ApiModelProperty("扣款方式")
    @NotNull(message = "扣款方式")
    private DeductWayEnum deductWayEnum;

    /**
     * 扣款渠道
     */
    @ApiModelProperty("扣款渠道，RepayWayEnum.THIRD_PAY_DEDUCT 必填")
    private String deductChannel;

    /**
     * 扣款流水号
     */
    @ApiModelProperty("扣款流水号，RepayWayEnum.THIRD_PAY_DEDUCT 必填")
    private String deductBizSerialNo;

    /**
     * 扣款商户号
     */
    @ApiModelProperty("扣款商户号，RepayWayEnum.THIRD_PAY_DEDUCT 必填")
    private String deductMerchantNo;

    /**
     * 扣款成功时间
     */
    @ApiModelProperty("扣款成功时间，RepayWayEnum.THIRD_PAY_DEDUCT 必填")
    private Date deductSuccessTime;

    /**
     * 扣款金额
     */
    @ApiModelProperty("扣款金额，RepayWayEnum.THIRD_PAY_DEDUCT 必填")
    private Integer deductAmount;

    @ApiModelProperty("扣款分账方，RepayWayEnum.THIRD_PAY_DEDUCT 必填")
    private String deductShareSubject;

    /**
     * 扣款分账金额
     */
    @ApiModelProperty("扣款分账金额，RepayWayEnum.THIRD_PAY_DEDUCT 必填")
    private Integer deductShareAmount;

    /**
     * 扣款策略码
     *
     */
    private String bizCode;

    /**
     * 协议渠道信息
     *
     */
    private List<PayContractInfo> payContractInfos;

}

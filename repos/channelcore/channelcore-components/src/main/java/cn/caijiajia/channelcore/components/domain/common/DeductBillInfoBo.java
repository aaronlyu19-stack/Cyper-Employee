package cn.caijiajia.channelcore.components.domain.common;

import cn.caijiajia.channelcore.constants.enums.DeductWayEnum;
import cn.caijiajia.channelcore.vo.PayContractInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 扣款单信息
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeductBillInfoBo {

    /**
     * 扣款方式
     */
    private DeductWayEnum deductWayEnum;

    /**
     * 扣款渠道，RepayWayEnum.THIRD_PAY_DEDUCT 必填
     */
    private String deductChannel;

    /**
     * 扣款流水号，RepayWayEnum.THIRD_PAY_DEDUCT 必填
     */
    private String deductBizSerialNo;

    /**
     * 扣款商户号，RepayWayEnum.THIRD_PAY_DEDUCT 必填
     */
    private String deductMerchantNo;

    /**
     * 扣款成功时间，RepayWayEnum.THIRD_PAY_DEDUCT 必填
     */
    private Date deductSuccessTime;

    /**
     * 扣款金额，RepayWayEnum.THIRD_PAY_DEDUCT 必填
     */
    private Integer deductAmount;

    /**
     * 扣款分账金额，RepayWayEnum.THIRD_PAY_DEDUCT 必填
     */
    private String deductShareSubject;

    /**
     * 扣款分账金额，RepayWayEnum.THIRD_PAY_DEDUCT 必填
     */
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

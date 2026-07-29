package cn.caijiajia.channelcore.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 扣款信息封装
 */
@Setter
@Getter
public class DeductBillVo {
    /**
     * 扣款流水号
     */
    private String deductBillNo;

    /**
     * 支付渠道流水号
     */
    private String channelSerial;

    /**
     * 扣款渠道
     */
    private String dedcutChannel;

}

package cn.caijiajia.accountingoperation.bo.chargeup;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;


/**
 * 订单匹配信息对象
 * @author xiayu
 */
@Getter
@Setter
public class DeductMatchInfoBo {

    /**
     * 扣款流水号
     */
    private String deductNo;

    /**
     * 银行流水号
     */
    private String bankSerial;

    /**
     * 还款金额
     */
    private int amount;

    /**
     * 顺序
     */
    private int sequence;

    /**
     * 挂账渠道
     */
    private String chargeUpChannel;

    /**
     * 挂账渠道类型：线上/线下
     */
    private String chargeUpChannelType;
}

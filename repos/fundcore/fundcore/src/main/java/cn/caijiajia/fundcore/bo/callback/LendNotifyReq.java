package cn.caijiajia.fundcore.bo.callback;

import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.Data;

import java.util.Date;

/**
 * 放款回调通知结果
 *
 * @Author wangjingyuan
 * @Date 2019-12-16 11:38
 * @Version 1.0
 **/
@Data
public class LendNotifyReq implements IBaseResult {

    /**
     * 状态
     */
    StatusEnum status;

    /**
     * 返回码
     */
    String retCode;

    /**
     * 返回消息
     */
    String retMsg;

    /**
     * 资方借据号
     */
    String loanNo;

    /**
     * 申请流水号
     */
    String transSerial;

    /**
     * 还呗订单号
     */
    String orderNo;

    /**
     * 实际放款日期
     */
    private Date actualLendDt;
}

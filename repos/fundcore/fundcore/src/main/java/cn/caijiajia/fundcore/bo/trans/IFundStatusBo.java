package cn.caijiajia.fundcore.bo.trans;

import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;
import cn.caijiajia.fundcore.enums.OrderStatusExEnum;

import java.util.Date;

/**
 * 资方状态Bo
 *
 * @Author wangjingyuan
 * @Date 2019-09-20 17:28
 * @Version 1.0
 **/
public interface IFundStatusBo extends IBankAware {

    /**
     * 获取订单消息
     *
     * @return
     */
    String getStageOrderNo();

    /**
     * 获取订单资方状态
     *
     * @return
     */
    OrderStatusExEnum getFundStatus();

    /**
     * 设置订单资方状态
     *
     * @param fundStatus
     */
    void setFundStatus(OrderStatusExEnum fundStatus);

    /**
     * 设置放款日期
     *
     * @return
     */
    Date getBizDate();

}

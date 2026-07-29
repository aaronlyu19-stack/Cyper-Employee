package cn.caijiajia.fundcore.bo.trans;

import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;

/**
 * 结清消息处理
 *
 * @Author wangjingyuan
 * @Date 2019-09-26 14:49
 * @Version 1.0
 **/
public interface ISettlementTransBo extends IBankAware {

    /**
     * 获取订单号
     *
     * @return
     */
    String getStageOrderNo();

    /**
     * 获取业务类型
     *
     * @return
     */
    String getBizType();
}

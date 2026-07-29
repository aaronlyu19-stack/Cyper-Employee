package cn.caijiajia.fundcore.bo.esign;

import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;
import cn.caijiajia.fundcore.enums.BizSupportEnum;

import java.util.Date;

/**
 * esign回灌Bo
 *
 * @Author wangjingyuan
 * @Date 2019-08-06 16:46
 * @Version 1.0
 **/
public interface IEsignRechargeBo extends IBankAware {

    /**
     * 获取订单号
     *
     * @return
     */
    String getStageOrderNo();

    /**
     * 获取业务阶段
     *
     * @return
     */
    BizSupportEnum getBizSupport();

    /**
     * 获取回灌日期
     *
     * @return
     */
    Date getRechargeDt();
}

package cn.caijiajia.fundcore.service.fundcore.credit.access;

import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;

/**
 * 授信申请信息
 *
 * @Author wangjingyuan
 * @Date 2019-10-25 18:02
 * @Version 1.0
 **/
public interface ICreditApplyBo extends IBankAware {

    /**
     * 获取用户Id
     *
     * @return
     */
    String getUid();

    /**
     * 获取业务流水号
     *
     * @return
     */
    String getBizSerial();

}

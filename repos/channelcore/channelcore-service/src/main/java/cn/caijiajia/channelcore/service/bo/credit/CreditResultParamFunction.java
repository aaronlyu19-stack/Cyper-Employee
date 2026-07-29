package cn.caijiajia.channelcore.service.bo.credit;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;

/**
 * @author xun.wang
 * @description CreditResultParamFunction
 * @date 2020/9/21 11:37 上午
 */
@FunctionalInterface
public interface CreditResultParamFunction {

    /**
     * 参数转换
     * @param ua
     * @return
     */
    CreditResultNotifyBo convert(UserApply ua);


}

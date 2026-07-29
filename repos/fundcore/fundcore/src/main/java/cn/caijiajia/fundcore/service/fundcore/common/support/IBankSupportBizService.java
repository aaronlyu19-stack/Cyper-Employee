package cn.caijiajia.fundcore.service.fundcore.common.support;

import cn.caijiajia.fundcore.enums.BizSupportEnum;

/**
 * 业务支持判断Service
 *
 * @Author wangjingyuan
 * @Date 2019-05-10 10:54
 * @Version 1.0
 **/
public interface IBankSupportBizService {

    /**
     * 判断资方是否支持业务类型
     *
     * @param bank
     * @param bizSupport
     * @return
     */
    boolean isBankSupportBiz(String bank, BizSupportEnum bizSupport);
}

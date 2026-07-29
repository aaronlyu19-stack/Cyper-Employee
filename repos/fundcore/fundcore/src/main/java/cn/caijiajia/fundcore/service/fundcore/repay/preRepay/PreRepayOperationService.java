package cn.caijiajia.fundcore.service.fundcore.repay.preRepay;

import cn.caijiajia.bankgateway.common.req.RepayReq;

import java.util.List;

/**
 * @Description: 预还款接口
 * @Author: zhanghua
 * @CreateDate: 2019/5/8 8:47 PM
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/5/8 8:47 PM
 * @UpdateRemark:
 * @Version: 1.0
 */
public interface PreRepayOperationService {

    /**
     * 是否支持对应的资方
     *
     * @param bank 资方
     * @return true：支持资方；false：不支持资方
     */
    boolean supportBank(String bank);

}



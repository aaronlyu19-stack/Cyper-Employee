package cn.caijiajia.fundcore.service.customerinfo;

import cn.caijiajia.fundcore.bo.common.CustomerInfoUpdateBo;

/**
 * 客户信息处理接口
 *
 * @author liuchenglong
 * @date 2021/08/02/10:25 上午
 */
public interface CustomerInfoHandleService {

    /**
     * 客户信息更新通知
     *
     * @param customerInfo 客户变更的信息
     */
    void customerInfoUpdateNotify(CustomerInfoUpdateBo customerInfo);
}

package cn.caijiajia.fundcore.service.customerinfo;

import cn.caijiajia.fundcore.bo.common.CustomerInfoUpdateBo;

/**
 * 客户信息组装 接口
 *
 * @author liuchenglong
 * @date 2021/07/30/11:36 上午
 */
public interface CustomerInfoAssembleService {

    /**
     * 组装参数
     *
     * @param customerInfo 客户变更信息
     * @return 组装完成的参数
     */
    String assembleParam(CustomerInfoUpdateBo customerInfo);

    /**
     * 判断是否需要通知资方
     *
     * @param customerInfo 客户变更信息
     * @return true-需要通知，false-不用通知
     */
    boolean needNotify(CustomerInfoUpdateBo customerInfo);
}

package cn.caijiajia.repayengine.service.repay;

import cn.caijiajia.repayengine.repository.dto.TRepayApply;

/**
 * 还款数据复制服务接口
 * @author: wuqingwu
 * @create: 2025/12/12
 */
public interface IRepayDataCopyService {

    /**
     * 处理还款申请数据同步
     *
     * @param save 任务参数
     */
    void dealRepayApply(TRepayApply save);
}
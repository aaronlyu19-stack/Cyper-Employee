package cn.caijiajia.accountingoperation.service.tagbatch;

/**
 * date 2019/12/6
 * time 下午5:40
 *
 * @author lizhuang
 */
public interface TagBatchService {

    /**
     * 快鱼逾期订单同步
     *
     * @param externalData
     */
    void kyOrderPlanSync(String externalData);

    /**
     * 打批信息推送
     *
     * @param externalData
     */
    void tagBatchPush(String externalData);

    /**
     * 处理年末大批量数据（约200w+）数据是，工单发起完成后，合并批次号为一个
     * 格式：[新批次号,备注]
     * @param externalData
     */
    void mergeBatchNo(String externalData) throws InterruptedException;

    /**
     * 重试批量信息推送
     * @param externalData
     */
    void tagBatchPushRetry(String externalData);
}

package cn.caijiajia.loancore.component.service.income;

import java.util.List;

/**
 * 文件入账处理
 *
 * @author wangzhicheng
 **/
public interface FileIncomeHandler {

    /**
     * 保存文件入账详情
     *
     * @param lines 文件行数据
     */
    void saveFileDetails(List<String> lines);

    /**
     * 获取文件入账行数
     *
     * @param batchNo 批次号
     * @return 文件行数
     */
    Long countByCondition(String batchNo);

    /**
     * 删除文件入账明细
     *
     * @param batchNo 批次号
     * @param deleteBatchSize 删除批次大小
     */
    void deleteAllByBatchNo(String batchNo, Integer deleteBatchSize);
}

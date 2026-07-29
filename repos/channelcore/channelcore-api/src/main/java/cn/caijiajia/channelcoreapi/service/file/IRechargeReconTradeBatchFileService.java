package cn.caijiajia.channelcoreapi.service.file;

import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;

/**
 * 
 * @author shaowei.duan
 * @date 2025-06-22
 */
public interface IRechargeReconTradeBatchFileService {
    /**
     * 账务(回灌|回传)文件处理
     * 
     * @param rechargeRecordFileBO 账务回灌文件对账
     */
    void handleTradeBatchFile(RechargeReconFileBO rechargeRecordFileBO);
    /**
     * 账务(回灌|回传)分片处理
     * 
     * @param rechargeRecordFileBO 账务回灌文件对账
     */
    void handleTradeBatchFileSharding (RechargeReconFileBO rechargeRecordFileBO);
    /**
     * 账务(回灌|回传)分片合并处理
     * 1、读取当前回罐文件状态GOAL_PROCESSING任务
     * 2、读取任务分片列表数据
     * 3、分片任务都SUCCESS后执行后续动作
     *    3.1、账务回罐任务会通知zhxloancore
     *    3.2、回罐协议任务修改回罐文件状态SUCCESS
     * @param rechargeRecordFileBO 账务回灌文件对账
     */
    void handleTradeBatchFileShardingMerge(RechargeReconFileBO rechargeRecordFileBO);
}

package cn.caijiajia.channelcoreapi.service.file;

import java.util.List;

import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;

/**
 * 
 * @author shaowei.duan
 * @date 2025-06-22
 */
public interface ReconTradeFileActuator {

    void reconTradeBatchExecPreNormal(RechargeReconFileBO rechargeRecordFileBO, TradeBatchFile tradeBatchFile);
    
    void reconTradeBatchExecPreNormalPersis(RechargeReconFileBO rechargeRecordFileBO, TradeBatchFile tradeBatchFile);
    
    void reconTradeBatchSharding(RechargeReconFileBO rechargeRecordFileBO, TradeBatchFile tradeBatchFile);
    
    void reconTradeBatchShardingMerge(RechargeReconFileBO rechargeRecordFileBO, TradeBatchFile tradeBatchFile, List<TradeBatchDetailFile> detail);
    
    TradeBatchFileType getFileType();
    
    TradeBatchFileTransfer getFileTransfer();
}

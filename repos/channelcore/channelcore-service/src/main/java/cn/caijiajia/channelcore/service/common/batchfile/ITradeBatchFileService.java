package cn.caijiajia.channelcore.service.common.batchfile;

import java.util.List;

import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;

public interface ITradeBatchFileService {

	List<TradeBatchFile> findAllByChannelAndFileTypeAndBatchNo (String channel,
    		String fileType, String batchNo) ;


	List<TradeBatchFile> findAllByChannelAndFileTypeAndBatchNoAndFileUuid (String channel,
																			String fileType,
																		   String batchNo,
																		   String fileUuid) ;

    /**
     * 查询渠道批次下的文件任务
     *
     * @param channel
     * @param batchNo
     * @return
     */
    List<TradeBatchFile> findAllByChannelAndBatchNo(String channel, String batchNo);
}

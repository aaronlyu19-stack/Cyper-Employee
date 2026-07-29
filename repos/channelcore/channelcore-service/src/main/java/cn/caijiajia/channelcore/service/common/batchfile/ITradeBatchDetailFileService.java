package cn.caijiajia.channelcore.service.common.batchfile;

import java.util.List;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchDetailFile;

public interface ITradeBatchDetailFileService {

	List<TradeBatchDetailFile> findAllByChannelAndBatchNo(String channel, String batchNo);
	
	TradeBatchDetailFile findAllByChannelAndBatchUuid(String channel,
    		String batchUuid);
}

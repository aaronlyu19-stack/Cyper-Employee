package cn.caijiajia.channelcore.service.common.batchfile.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.TradeBatchDetailFileWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchDetailFile;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchDetailFileService;

@Service
public class TradeBatchDetailFileServiceImpl implements ITradeBatchDetailFileService{

	protected final Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private TradeBatchDetailFileWrapMapper tradeBatchDetailFileWrapMapper;
	
	@Override
	public List<TradeBatchDetailFile> findAllByChannelAndBatchNo(String channel,
			String batchNo) {
		return tradeBatchDetailFileWrapMapper.findAllByChannelAndBatchNo(channel, batchNo);
	}
	
	@Override
	public TradeBatchDetailFile findAllByChannelAndBatchUuid(String channel, String fileUuid) {
		List<TradeBatchDetailFile> batchDetailList = tradeBatchDetailFileWrapMapper.findAllByChannelAndBatchUuid(channel, fileUuid);
		return (batchDetailList!=null && batchDetailList.size() > 0)?
				batchDetailList.get(0):null;
	}
}

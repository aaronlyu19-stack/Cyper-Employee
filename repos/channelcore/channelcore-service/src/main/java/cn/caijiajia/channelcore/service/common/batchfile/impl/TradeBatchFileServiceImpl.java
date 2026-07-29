package cn.caijiajia.channelcore.service.common.batchfile.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.TradeBatchFileWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;

@Service
public class TradeBatchFileServiceImpl implements ITradeBatchFileService {
	
	protected final Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private TradeBatchFileWrapMapper tradeBatchFileWrapMapper;
	
	@Override
	public List<TradeBatchFile> findAllByChannelAndFileTypeAndBatchNo(String channel, String fileType, String batchNo) {
		return tradeBatchFileWrapMapper.findAllByChannelAndFileTypeAndBatchNo(channel, fileType, batchNo);
	}

	@Override
	public List<TradeBatchFile> findAllByChannelAndFileTypeAndBatchNoAndFileUuid(String channel, String fileType, String batchNo,String fileUuid) {
		return tradeBatchFileWrapMapper.findAllByChannelAndFileTypeAndBatchNoAndFileUuid(channel, fileType, batchNo,fileUuid);
	}

	@Override
	public List<TradeBatchFile> findAllByChannelAndBatchNo(String channel, String batchNo) {
		return tradeBatchFileWrapMapper.findAllByChannelAndBatchNo(channel, batchNo);
	}
}

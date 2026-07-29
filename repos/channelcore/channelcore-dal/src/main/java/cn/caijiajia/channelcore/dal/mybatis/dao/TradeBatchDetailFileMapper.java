package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchDetailFile;

public interface TradeBatchDetailFileMapper {
    int insert(TradeBatchDetailFile record);

    int insertSelective(TradeBatchDetailFile record);

    TradeBatchDetailFile selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(TradeBatchDetailFile record);

    int updateByPrimaryKeyWithBLOBs(TradeBatchDetailFile record);

    int updateByPrimaryKey(TradeBatchDetailFile record);
}
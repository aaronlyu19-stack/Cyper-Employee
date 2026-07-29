package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;

public interface TradeBatchFileMapper {
    int insert(TradeBatchFile record);

    int insertSelective(TradeBatchFile record);

    TradeBatchFile selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(TradeBatchFile record);

    int updateByPrimaryKey(TradeBatchFile record);
}
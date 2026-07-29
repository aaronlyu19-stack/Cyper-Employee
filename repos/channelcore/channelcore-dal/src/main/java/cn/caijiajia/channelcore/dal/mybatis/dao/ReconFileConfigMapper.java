package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.ReconFileConfig;

public interface ReconFileConfigMapper {
    int insert(ReconFileConfig record);

    int insertSelective(ReconFileConfig record);

    ReconFileConfig selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(ReconFileConfig record);

    int updateByPrimaryKey(ReconFileConfig record);
}
package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.ParamsMapConfig;

public interface ParamsMapConfigMapper {
    int insert(ParamsMapConfig record);

    int insertSelective(ParamsMapConfig record);

    ParamsMapConfig selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(ParamsMapConfig record);

    int updateByPrimaryKey(ParamsMapConfig record);
}
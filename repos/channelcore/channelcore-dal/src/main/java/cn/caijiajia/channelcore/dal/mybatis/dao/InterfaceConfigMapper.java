package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.InterfaceConfig;

public interface InterfaceConfigMapper {
    int insert(InterfaceConfig record);

    int insertSelective(InterfaceConfig record);

    InterfaceConfig selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(InterfaceConfig record);

    int updateByPrimaryKey(InterfaceConfig record);
}
package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.OfflineAccess;

import java.util.List;

public interface OfflineAccessMapper {
    int insert(OfflineAccess record);

    int insertSelective(OfflineAccess record);

    OfflineAccess selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(OfflineAccess record);

    int updateByPrimaryKeyWithBLOBs(OfflineAccess record);

    int updateByPrimaryKey(OfflineAccess record);

    void batchInsert(List<OfflineAccess> offlineAccessList);
}
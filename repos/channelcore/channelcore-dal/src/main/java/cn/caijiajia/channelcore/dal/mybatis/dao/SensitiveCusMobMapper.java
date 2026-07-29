package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.SensitiveCusMob;

import java.util.List;

public interface SensitiveCusMobMapper {
    int insert(SensitiveCusMob record);

    int insertSelective(SensitiveCusMob record);

    SensitiveCusMob selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(SensitiveCusMob record);

    int updateByPrimaryKey(SensitiveCusMob record);

    void batchInsert(List<SensitiveCusMob> sensitiveCusMobs);
}
package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.DataRepairRecord;

public interface DataRepairRecordMapper {
    int insert(DataRepairRecord record);

    int insertSelective(DataRepairRecord record);

    DataRepairRecord selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(DataRepairRecord record);

    int updateByPrimaryKeyWithBLOBs(DataRepairRecord record);

    int updateByPrimaryKey(DataRepairRecord record);
}
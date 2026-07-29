package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.constants.datafix.DealStatus;
import cn.caijiajia.channelcoreapi.repository.mapper.ApiDataRepairRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.DataRepairRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * <p>
 * Copyright (C) 2025/11/12 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/11/12 20:08
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 文档主要内容及变更信息说明
 * @datetime 2025/11/12 20:08
 **/
@Repository
public class DataRepairRecordRepository {
    @Autowired
    private ApiDataRepairRecordMapper dataRepairRecordMapper;

    /**
     * 初始化数据修复记录
     *
     * @param dataRepairRecord 数据修复记录
     */
    public DataRepairRecord init(DataRepairRecord dataRepairRecord) {
        dataRepairRecordMapper.save(dataRepairRecord);
        return dataRepairRecord;
    }

    /**
     * 更新数据修复记录
     *
     * @param dataRepairRecord 数据修复记录
     */
    public void update(DataRepairRecord dataRepairRecord, DealStatus dealStatus, String message) {
        Condition<DataRepairRecord> condition = new Condition<>(DataRepairRecord.class);
        condition.and().andEqual(DataRepairRecord::getId, dataRepairRecord.getId());
        dataRepairRecordMapper.update(new DataRepairRecord()
                .setDealStatus(dealStatus)
                .setMsg(message), condition);
    }
}

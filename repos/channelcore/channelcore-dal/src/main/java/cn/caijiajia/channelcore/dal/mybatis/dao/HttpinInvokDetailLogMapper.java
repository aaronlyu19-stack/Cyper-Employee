package cn.caijiajia.channelcore.dal.mybatis.dao;


import java.util.List;

import org.apache.ibatis.annotations.Param;

import cn.caijiajia.channelcore.dal.mybatis.model.HttpinInvokDetailLog;

public interface HttpinInvokDetailLogMapper {
    int insert(HttpinInvokDetailLog record);

    int insertSelective(HttpinInvokDetailLog record);

    HttpinInvokDetailLog selectByPrimaryKey(Long id);
    
	int batchInsertonDupkeyUpd(@Param("httpinInvoklogLists") List<HttpinInvokDetailLog> httpinInvoklogLists);
}
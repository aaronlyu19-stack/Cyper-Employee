package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;

public interface EncryptDecryptConfigMapper {
    int insert(EncryptDecryptConfigWithBLOBs record);

    int insertSelective(EncryptDecryptConfigWithBLOBs record);

    EncryptDecryptConfigWithBLOBs selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(EncryptDecryptConfigWithBLOBs record);

    int updateByPrimaryKeyWithBLOBs(EncryptDecryptConfigWithBLOBs record);

    int updateByPrimaryKey(EncryptDecryptConfig record);
}
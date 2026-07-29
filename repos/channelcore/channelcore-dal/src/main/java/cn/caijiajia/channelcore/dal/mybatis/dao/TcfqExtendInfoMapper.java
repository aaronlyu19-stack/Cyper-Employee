package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.TcfqExtendInfo;

public interface TcfqExtendInfoMapper {
    int insert(TcfqExtendInfo record);

    int insertSelective(TcfqExtendInfo record);

    TcfqExtendInfo selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(TcfqExtendInfo record);

    int updateByPrimaryKey(TcfqExtendInfo record);
}
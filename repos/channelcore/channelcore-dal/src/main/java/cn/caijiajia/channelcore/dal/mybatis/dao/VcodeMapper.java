package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;

public interface VcodeMapper {
    int insert(Vcode record);

    int insertSelective(Vcode record);

    Vcode selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(Vcode record);

    int updateByPrimaryKey(Vcode record);
}
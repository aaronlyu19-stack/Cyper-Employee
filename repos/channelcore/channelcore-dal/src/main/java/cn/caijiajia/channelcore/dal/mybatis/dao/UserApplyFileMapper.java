package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;

public interface UserApplyFileMapper {
    int insert(UserApplyFile record);

    int insertSelective(UserApplyFile record);

    UserApplyFile selectByPrimaryKey(Long id);
}
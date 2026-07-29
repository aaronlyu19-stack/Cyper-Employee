package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

public interface UserApplyLogMapper {
    int insert(UserApplyLog record);

    int insertSelective(UserApplyLog record);

    UserApplyLog selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(UserApplyLog record);

    int updateByPrimaryKey(UserApplyLog record);

    int upualogStatusAndMsgAndApplyInfoByChannelAndUidAndLawid(@Param("uid") String uid,
                                                               @Param("channel") String channel,
                                                               @Param("status") String status ,
                                                               @Param("message") String message ,
                                                               @Param("lawid")String lawid,
                                                               @Param("applyInfo")String applyInfo);

    UserApplyLog selectSelective(UserApplyLog record);

}
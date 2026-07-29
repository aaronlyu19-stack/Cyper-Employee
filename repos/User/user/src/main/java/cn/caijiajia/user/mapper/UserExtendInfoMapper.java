package cn.caijiajia.user.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.user.domain.UserExtendInfo;
import org.apache.ibatis.annotations.Param;

public interface UserExtendInfoMapper extends BaseMapper<UserExtendInfo> {

    int deleteByUid(@Param("uid") String uid);
}

package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.UserRegistryJxd;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * jxd用户
 * @author : zds
 * @date : 2024/9/10 9:30
 */
public interface UserRegistryJxdMapper {
    int deleteByPrimaryKey(Long id);

    int insert(UserRegistryJxd record);

    int insertSelective(UserRegistryJxd record);

    UserRegistryJxd selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(UserRegistryJxd record);

    int updateByPrimaryKey(UserRegistryJxd record);

    int batchInsert(@Param("list") List<UserRegistryJxd> list);

    List<UserRegistryJxd> selectByUid(@Param("uid")String uid);

    List<UserRegistryJxd> selectByUidAndMobile(@Param("uid")String uid,@Param("mobile")String mobile);




}
package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.UserTmp;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author : zds
 * @date : 2022/1/12 下午 3:14
 */
public interface UserTmpMapper {
    int deleteByPrimaryKey(String uid);

    int insert(UserTmp record);

    int insertSelective(UserTmp record);

    UserTmp selectByPrimaryKey(String uid);

    int updateByPrimaryKeySelective(UserTmp record);

    int updateByPrimaryKey(UserTmp record);

    List<UserTmp> selectByUpdatedAtLessThanEqual(@Param("maxUpdatedAt")String maxUpdatedAt,@Param("limit")Integer limit);


}
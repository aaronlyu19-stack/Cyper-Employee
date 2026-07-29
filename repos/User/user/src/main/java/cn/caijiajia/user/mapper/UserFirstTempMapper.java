package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.UserFirstTemp;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * @author : zds
 * @date : 2022/7/18 下午 2:01
 */
public interface UserFirstTempMapper {
    int deleteByPrimaryKey(String uid);

    int insert(UserFirstTemp record);

    int insertSelective(UserFirstTemp record);

    UserFirstTemp selectByPrimaryKey(String uid);

    int updateByPrimaryKeySelective(UserFirstTemp record);

    int updateByPrimaryKey(UserFirstTemp record);

    int batchInsert(@Param("list") List<UserFirstTemp> list);

    List<UserFirstTemp> selectByStatusNot(@Param("status")String status, @Param("limit") Integer limit);


}
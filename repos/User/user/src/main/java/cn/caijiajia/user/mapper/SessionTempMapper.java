package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.SessionTemp;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * @author : zds
 * @date : 2024/5/23 9:21
 */
public interface SessionTempMapper {
    int deleteByPrimaryKey(@Param("uid") String uid, @Param("appName") String appName);

    int insert(SessionTemp record);

    int insertSelective(SessionTemp record);

    SessionTemp selectByPrimaryKey(@Param("uid") String uid, @Param("appName") String appName);

    int updateByPrimaryKeySelective(SessionTemp record);

    int updateByPrimaryKey(SessionTemp record);

    int batchInsert(@Param("list") List<SessionTemp> list);

    List<SessionTemp> selectLimit(@Param("limit") Integer limit);


}
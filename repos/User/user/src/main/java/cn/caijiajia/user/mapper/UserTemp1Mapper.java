package cn.caijiajia.user.mapper;
import java.util.Collection;

import cn.caijiajia.user.domain.UserTemp1;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * @author : zds
 * @date : 2023/4/9 下午 4:33
 */
public interface UserTemp1Mapper {
    int deleteByPrimaryKey(String uid);

    int insert(UserTemp1 record);

    int insertSelective(UserTemp1 record);

    UserTemp1 selectByPrimaryKey(String uid);

    int updateByPrimaryKeySelective(UserTemp1 record);

    int updateByPrimaryKey(UserTemp1 record);

    int batchInsert(@Param("list") List<UserTemp1> list);

    List<UserTemp1> selectByStatusNotIn(@Param("statusCollection") Collection<String> statusCollection, @Param("limit") Integer limit);

    List<UserTemp1> selectByStatus(@Param("status") String status, @Param("limit") Integer limit);

    int updateStatusByUid(@Param("updatedStatus")String updatedStatus,@Param("uid")String uid);

    List<UserTemp1> selectByUid(@Param("uid")String uid);



}
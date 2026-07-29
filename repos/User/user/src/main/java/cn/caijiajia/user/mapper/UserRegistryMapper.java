package cn.caijiajia.user.mapper;
import java.util.Collection;

import cn.caijiajia.user.domain.UserRegistry;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * @author : zds
 * @date : 2024/6/19 20:13
 */
public interface UserRegistryMapper {
    int deleteByPrimaryKey(Long id);

    int insert(UserRegistry record);

    int insertSelective(UserRegistry record);

    UserRegistry selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(UserRegistry record);

    int updateByPrimaryKey(UserRegistry record);

    int batchInsert(@Param("list") List<UserRegistry> list);

    List<UserRegistry> selectByMobile(@Param("mobile")String mobile);

    List<UserRegistry> selectByMobileOrderByUpdatedAt(@Param("mobile")String mobile);

    List<UserRegistry> selectByUid(@Param("uid")String uid);

    int updateStatusByUid(@Param("updatedStatus")String updatedStatus,@Param("uid")String uid);

    int updateMobileAndMobileMd5ByUid(@Param("updatedMobile")String updatedMobile,@Param("updatedMobileMd5")String updatedMobileMd5,@Param("uid")String uid);

    int updateMobileAndMobileMd5AndStatusByUid(@Param("updatedMobile") String updatedMobile, @Param("updatedMobileMd5") String updatedMobileMd5, @Param("status") String status, @Param("uid") String uid);

    int deleteByUid(@Param("uid")String uid);

    List<UserRegistry> selectAllByUid(@Param("uid")String uid);

    List<UserRegistry> queryAllByUidAndMobileOrderByCreatedAtDesc(@Param("uid")String uid,@Param("mobile")String mobile);

    List<UserRegistry> queryAllByUidInAndMobileIn(@Param("uidCollection")Collection<String> uidCollection,@Param("mobileCollection")Collection<String> mobileCollection);












}
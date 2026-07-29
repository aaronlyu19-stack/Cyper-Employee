package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * UserNoSuffixMapper
 * @author : zds
 * @date : 2025/5/7 20:18
 */
public interface UserNoSuffixMapper {
	/**
	 * selectByNickNameNotInAndLimit
	 * @param nickname nickname
	 * @param limit limit
	 * @return user
	 */
	List<User> selectByNickNameNotInAndLimit(@Param("nickname") String nickname, @Param("limit") Integer limit);

	/**
	 * updateVirtualByUid
	 * @param uid uid
	 * @param nickname nickname
	 */
	int updateVirtualByUid(@Param("uid") String uid, @Param("nickname") String nickname);
}

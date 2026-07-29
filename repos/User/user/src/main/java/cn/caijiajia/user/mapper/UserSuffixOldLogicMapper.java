package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 带后缀的表，根据老逻辑查询sql（空跑验证）
 * @author : zds
 * @date : 2025/5/7 17:21
 */
public interface UserSuffixOldLogicMapper {
	/**
	 * where u.mobile = #{mobile} and u.status is null
	 * @param mobile mobile
	 * @return uid
	 */
	String findByMobileAndStatusIsNull(@Param("mobile") String mobile);

	/**
	 * where u.mobile = #{mobile}
	 * @param mobile mobile
	 * @return uid
	 */
	String findByMobile(@Param("mobile") String mobile);

	/**
	 *
	 * where mobile in
	 * <foreach collection="mobiles" item="mobile" open="(" separator="," close=")">
	 * 	#{mobile}
	 * </foreach>
	 *
	 * @param mobiles mobiles
	 * @return uid 列表
	 */
	List<String> findByMobiles(@Param("mobiles") List<String> mobiles);


	/**
	 * where mobile in(#{mobile}, concat(#{mobile}, '_1')) AND status='CLOSED'
	 * @param mobile mobile
	 * @return uid
	 */
	List<String> findByMobileAndStatusClosed(@Param("mobile") String mobile);

	/**
	 * where mobile like concat(#{likeMobile,jdbcType=VARCHAR},'%')
	 * @param mobile mobile
	 * @return uid
	 */
	List<String> findByMobileLike(@Param("mobile") String mobile);

	/**
	 * findUsersByMobileLike
	 * @param mobile mobile
	 * @return User
	 */
	List<User> findUsersByMobileLike(@Param("mobile") String mobile);
}

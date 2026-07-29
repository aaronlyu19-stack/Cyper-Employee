package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 不带后缀的表，根据新逻辑查询sql（空跑验证）
 * @author : zds
 * @date : 2025/5/7 17:54
 */
public interface UserNoSuffixNewLogicMapper {
	/**
	 * where u.mobile = #{mobile} and u.status is null
	 * @param mobile mobile
	 * @return uid
	 */
	List<User> findByMobileAndStatusIsNull(@Param("mobile") String mobile);

	/**
	 * where u.mobile = #{mobile}
	 * @param mobile mobile
	 * @return uid
	 */
	List<User> findByMobile(@Param("mobile") String mobile);


	/**
	 * where mobile in(#{mobile}, concat(#{mobile}, '_1')) AND status='CLOSED'
	 * @param mobile mobile
	 * @return uid
	 */
	List<User> findByMobileAndStatusClosed(@Param("mobile") String mobile);

	/**
	 * where mobile like concat(#{likeMobile,jdbcType=VARCHAR},'%')
	 * @param mobile mobile
	 * @return uid
	 */
	List<User> findByMobileLike(@Param("mobile") String mobile);
}

package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.ThirdPartyPlatformInfo;
import cn.caijiajia.user.domain.ThirdPartyPlatformInfoExample;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface ThirdPartyPlatformInfoMapper {
	int countByExample(ThirdPartyPlatformInfoExample example);

	int deleteByExample(ThirdPartyPlatformInfoExample example);

	@Delete({
			"delete from `third_party_platform_info`",
			"where `id` = #{id,jdbcType=BIGINT}"
	})
	int deleteByPrimaryKey(Long id);

	@Insert({
			"insert into `third_party_platform_info` (`third_party_platform`, `app_type`, ",
			"`app_id`, `open_id`, `union_id`, ",
			"`uid`, `nickname`, `user_info`, ",
			"`user_setting`, `created_at`, ",
			"`updated_at`)",
			"values (#{thirdPartyPlatform,jdbcType=VARCHAR}, #{appType,jdbcType=VARCHAR}, ",
			"#{appId,jdbcType=VARCHAR}, #{openId,jdbcType=VARCHAR}, #{unionId,jdbcType=VARCHAR}, ",
			"#{uid,jdbcType=VARCHAR}, #{nickname,jdbcType=VARCHAR}, #{userInfo,jdbcType=VARCHAR}, ",
			"#{userSetting,jdbcType=VARCHAR}, #{createdAt,jdbcType=TIMESTAMP}, ",
			"#{updatedAt,jdbcType=TIMESTAMP})"
	})
	@Options(useGeneratedKeys=true,keyProperty="id")
	int insert(ThirdPartyPlatformInfo record);

	int insertSelective(ThirdPartyPlatformInfo record);

	List<ThirdPartyPlatformInfo> selectByExample(ThirdPartyPlatformInfoExample example);

	@Select({
			"select",
			"`id`, `third_party_platform`, `app_type`, `app_id`, `open_id`, `union_id`, `uid`, ",
			"`nickname`, `user_info`, `user_setting`, `created_at`, `updated_at`",
			"from `third_party_platform_info`",
			"where `id` = #{id,jdbcType=BIGINT}"
	})
	@ResultMap("BaseResultMap")
	ThirdPartyPlatformInfo selectByPrimaryKey(Long id);

	int updateByExampleSelective(@Param("record") ThirdPartyPlatformInfo record, @Param("example") ThirdPartyPlatformInfoExample example);

	int updateByExample(@Param("record") ThirdPartyPlatformInfo record, @Param("example") ThirdPartyPlatformInfoExample example);

	int updateByPrimaryKeySelective(ThirdPartyPlatformInfo record);

	@Update({
			"update `third_party_platform_info`",
			"set `third_party_platform` = #{thirdPartyPlatform,jdbcType=VARCHAR},",
			"`app_type` = #{appType,jdbcType=VARCHAR},",
			"`app_id` = #{appId,jdbcType=VARCHAR},",
			"`open_id` = #{openId,jdbcType=VARCHAR},",
			"`union_id` = #{unionId,jdbcType=VARCHAR},",
			"`uid` = #{uid,jdbcType=VARCHAR},",
			"`nickname` = #{nickname,jdbcType=VARCHAR},",
			"`user_info` = #{userInfo,jdbcType=VARCHAR},",
			"`user_setting` = #{userSetting,jdbcType=VARCHAR},",
			"`created_at` = #{createdAt,jdbcType=TIMESTAMP},",
			"`updated_at` = #{updatedAt,jdbcType=TIMESTAMP}",
			"where `id` = #{id,jdbcType=BIGINT}"
	})
	int updateByPrimaryKey(ThirdPartyPlatformInfo record);
}
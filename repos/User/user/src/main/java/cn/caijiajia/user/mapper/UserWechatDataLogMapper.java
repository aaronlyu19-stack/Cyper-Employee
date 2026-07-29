package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.UserWechatDataLog;
import cn.caijiajia.user.domain.UserWechatDataLogExample;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface UserWechatDataLogMapper {
    int countByExample(UserWechatDataLogExample example);

    int deleteByExample(UserWechatDataLogExample example);

    @Delete({
        "delete from `user_wechat_data_log`",
        "where `id` = #{id,jdbcType=BIGINT}"
    })
    int deleteByPrimaryKey(Long id);

    @Insert({
        "insert into `user_wechat_data_log` (`batch_no`, `audit_status`, ",
        "`type`, `total_num`, ",
        "`success_num`, `fail_num`, ",
        "`created_at`, `updated_at`, ",
        "`operator`, `reviewer`, ",
        "`user_data`)",
        "values (#{batchNo,jdbcType=VARCHAR}, #{auditStatus,jdbcType=VARCHAR}, ",
        "#{type,jdbcType=VARCHAR}, #{totalNum,jdbcType=INTEGER}, ",
        "#{successNum,jdbcType=INTEGER}, #{failNum,jdbcType=INTEGER}, ",
        "#{createdAt,jdbcType=TIMESTAMP}, #{updatedAt,jdbcType=TIMESTAMP}, ",
        "#{operator,jdbcType=VARCHAR}, #{reviewer,jdbcType=VARCHAR}, ",
        "#{userData,jdbcType=CHAR})"
    })
    @Options(useGeneratedKeys=true,keyProperty="id")
    int insert(UserWechatDataLog record);

    int insertSelective(UserWechatDataLog record);

    List<UserWechatDataLog> selectByExample(UserWechatDataLogExample example);

    @Select({
        "select",
        "`id`, `batch_no`, `audit_status`, `type`, `total_num`, `success_num`, `fail_num`, ",
        "`created_at`, `updated_at`, `operator`, `reviewer`, `user_data`",
        "from `user_wechat_data_log`",
        "where `id` = #{id,jdbcType=BIGINT}"
    })
    @ResultMap("BaseResultMap")
    UserWechatDataLog selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") UserWechatDataLog record, @Param("example") UserWechatDataLogExample example);

    int updateByExample(@Param("record") UserWechatDataLog record, @Param("example") UserWechatDataLogExample example);

    int updateByPrimaryKeySelective(UserWechatDataLog record);

    @Update({
        "update `user_wechat_data_log`",
        "set `batch_no` = #{batchNo,jdbcType=VARCHAR},",
          "`audit_status` = #{auditStatus,jdbcType=VARCHAR},",
          "`type` = #{type,jdbcType=VARCHAR},",
          "`total_num` = #{totalNum,jdbcType=INTEGER},",
          "`success_num` = #{successNum,jdbcType=INTEGER},",
          "`fail_num` = #{failNum,jdbcType=INTEGER},",
          "`created_at` = #{createdAt,jdbcType=TIMESTAMP},",
          "`updated_at` = #{updatedAt,jdbcType=TIMESTAMP},",
          "`operator` = #{operator,jdbcType=VARCHAR},",
          "`reviewer` = #{reviewer,jdbcType=VARCHAR},",
          "`user_data` = #{userData,jdbcType=CHAR}",
        "where `id` = #{id,jdbcType=BIGINT}"
    })
    int updateByPrimaryKey(UserWechatDataLog record);
}
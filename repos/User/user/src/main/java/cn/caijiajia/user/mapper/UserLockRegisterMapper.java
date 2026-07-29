package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.UserLockRegister;
import cn.caijiajia.user.domain.UserLockRegisterExample;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface UserLockRegisterMapper {
    int countByExample(UserLockRegisterExample example);

    int deleteByExample(UserLockRegisterExample example);

    @Delete({
        "delete from `user_lock_register`",
        "where `id` = #{id,jdbcType=INTEGER}"
    })
    int deleteByPrimaryKey(Integer id);

    @Insert({
        "insert into `user_lock_register` (`id`, `uid`, ",
        "`mobile`, `lock_status`, ",
        "`updated_at`, `created_at`)",
        "values (#{id,jdbcType=INTEGER}, #{uid,jdbcType=VARCHAR}, ",
        "#{mobile,jdbcType=VARCHAR}, #{lockStatus,jdbcType=BIT}, ",
        "#{updatedAt,jdbcType=TIMESTAMP}, #{createdAt,jdbcType=TIMESTAMP})"
    })
    int insert(UserLockRegister record);

    int insertSelective(UserLockRegister record);

    List<UserLockRegister> selectByExample(UserLockRegisterExample example);

    @Select({
        "select",
        "`id`, `uid`, `mobile`, `lock_status`, `updated_at`, `created_at`",
        "from `user_lock_register`",
        "where `id` = #{id,jdbcType=INTEGER}"
    })
    @ResultMap("BaseResultMap")
    UserLockRegister selectByPrimaryKey(Integer id);

    int updateByExampleSelective(@Param("record") UserLockRegister record, @Param("example") UserLockRegisterExample example);

    int updateByExample(@Param("record") UserLockRegister record, @Param("example") UserLockRegisterExample example);

    int updateByPrimaryKeySelective(UserLockRegister record);

    @Update({
        "update `user_lock_register`",
        "set `uid` = #{uid,jdbcType=VARCHAR},",
          "`mobile` = #{mobile,jdbcType=VARCHAR},",
          "`lock_status` = #{lockStatus,jdbcType=BIT},",
          "`updated_at` = #{updatedAt,jdbcType=TIMESTAMP},",
          "`created_at` = #{createdAt,jdbcType=TIMESTAMP}",
        "where `id` = #{id,jdbcType=INTEGER}"
    })
    int updateByPrimaryKey(UserLockRegister record);
}
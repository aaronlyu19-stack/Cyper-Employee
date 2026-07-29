package cn.caijiajia.customercenter.migration.personas.mapper;

import cn.caijiajia.customercenter.migration.personas.po.PersonasUser;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * personas 库中 user 表 mapper
 *
 * @author 付晓飞
 * @date 2024/7/6 下午6:08
 */
public interface PersonasUserMapper  extends BaseMapper<PersonasUser> {
    @Select("select id,uid, \n" +
            "customer_no as customerNo, \n" +
            "created_at as createdAt, \n" +
            "updated_at as updatedAt  \n" +
            "from user where id between ${minId} and ${maxId}")
    List<PersonasUser> selectPersonasUser(@Param("minId") Long minId, @Param("maxId") Long maxId);

    @Select("select id,uid, \n" +
            "customer_no as customerNo, \n" +
            "created_at as createdAt, \n" +
            "updated_at as updatedAt  \n" +
            "from user where id = ${dataPk}")
    PersonasUser getUserById(@Param("dataPk") String dataPk);
}

package cn.caijiajia.user.mapper;
import java.util.Collection;

import cn.caijiajia.user.domain.PersonasUserTemp;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author : zds
 * @date : 2024/6/22 14:59
 */
public interface PersonasUserTempMapper {
    int deleteByPrimaryKey(Long id);

    int insert(PersonasUserTemp record);

    int insertSelective(PersonasUserTemp record);

    PersonasUserTemp selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(PersonasUserTemp record);

    int updateByPrimaryKey(PersonasUserTemp record);

    int batchInsert(@Param("list") List<PersonasUserTemp> list);

    List<PersonasUserTemp> selectLimit(@Param("limit") Integer limit);

    List<PersonasUserTemp> selectAllByCustomerNoNotIn(@Param("customerNoCollection") Collection<String> customerNoCollection, @Param("limit") Integer limit);


}
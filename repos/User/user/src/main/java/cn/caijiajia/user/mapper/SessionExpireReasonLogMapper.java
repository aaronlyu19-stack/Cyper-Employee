package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.SessionExpireReasonLog;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * @author : zds
 * @date : 2024/11/14 13:36
 */
public interface SessionExpireReasonLogMapper {
    int deleteByPrimaryKey(Long id);

    int insert(SessionExpireReasonLog record);

    int insertSelective(SessionExpireReasonLog record);

    SessionExpireReasonLog selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(SessionExpireReasonLog record);

    int updateByPrimaryKey(SessionExpireReasonLog record);

    int batchInsert(@Param("list") List<SessionExpireReasonLog> list);
}
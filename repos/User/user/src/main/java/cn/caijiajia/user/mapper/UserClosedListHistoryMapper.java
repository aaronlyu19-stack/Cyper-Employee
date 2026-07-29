package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.UserClosedListHistory;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * UserClosedListHistoryMapper
 *
 * @author huangchengkang
 * @date 2022/5/24 12:56
 */
public interface UserClosedListHistoryMapper {
    /**
     * 按状态和限制选择
     *
     * @param statusList 地位
     * @param limit  限度
     * @return {@link List}<{@link UserClosedListHistory}>
     */
    List<UserClosedListHistory> selectByStatusAndLimit(@Param("statusList") List<String> statusList,
                                                       @Param("limit") int limit);

    /**
     * 更新用户关闭列表历史状态
     *
     * @param uids       UID
     * @param status   to状态
     * @return int
     */
    int updateUserClosedListHistoryStatusBatch(@Param("uids") List<String> uids,
                                               @Param("status") String status);
    /**
     * 更新用户关闭列表历史状态
     *
     * @param uid       UID
     * @param status   to状态
     * @return int
     */
    int updateUserClosedListHistoryStatus(@Param("uid") String uid,
                                          @Param("status") String status);

    /**
     * 更新用户关闭列表历史状态
     *
     * @param uid       UID
     * @param fromStatus   from状态
     * @param toStatus   to状态
     * @return int
     */
    int updateUserClosedListHistoryStatusByLock(@Param("uid") String uid,
                                          @Param("fromStatus") String fromStatus,
                                          @Param("toStatus") String toStatus);
}

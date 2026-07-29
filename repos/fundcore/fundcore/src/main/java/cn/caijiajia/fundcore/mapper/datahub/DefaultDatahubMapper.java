package cn.caijiajia.fundcore.mapper.datahub;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * Created by huangshimin on 2022-02-10.
 */
public interface DefaultDatahubMapper {

    /**
     * 根据日期查询当天是否是工作日 day=yyyy-MM-dd
     * 是否工作日:1-是、0-否
     *
     * @return
     */
    @Select({"select is_work_day from dwa_dim_calendar_df where date_key=#{day,jdbcType=VARCHAR}"})
    String selectCurDayIsWorkDay(@Param("day") String day);

}

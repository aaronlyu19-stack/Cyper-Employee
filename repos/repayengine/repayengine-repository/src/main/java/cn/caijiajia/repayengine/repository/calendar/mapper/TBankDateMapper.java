package cn.caijiajia.repayengine.repository.calendar.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/03/04 15:27
 */
public interface TBankDateMapper {

    /**
     * 根据日期查询当天是否是工作日 day=yyyy-MM-dd
     * 是否工作日:1-是、0-否
     *
     * @return
     */
    @Select({"select is_work_day from dwa_dim_calendar_df where date_key=#{day,jdbcType=VARCHAR}"})
    String selectCurDayIsWorkDay(@Param("day") String day);
}

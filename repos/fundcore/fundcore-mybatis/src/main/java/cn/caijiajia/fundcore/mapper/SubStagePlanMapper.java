package cn.caijiajia.fundcore.mapper;

import cn.caijiajia.fundcore.domain.StagePlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * Created by huangshimin on 2021-04-06.
 */
@Mapper
public interface SubStagePlanMapper {

    @Select({"select distinct stage_order_no as stageOrderNo from stage_plan where fund_status = #{fundStatus,jdbcType=VARCHAR} and fund_repay_request_id is null and fund = #{fund,jdbcType=VARCHAR}  order by id limit 100"})
    List<StagePlan> selectByStatusAndExtraParam(@Param("fundStatus")String fundStatus, @Param("fund")String fund);
}

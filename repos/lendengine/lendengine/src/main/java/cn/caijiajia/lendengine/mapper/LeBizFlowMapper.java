package cn.caijiajia.lendengine.mapper;

import cn.caijiajia.lendengine.domain.TLendApply;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

public interface LeBizFlowMapper {

    @Select({
            "select `biz_serial` from lendengine.`t_lend_apply`" +
                    "where `biz_serial` in (select `biz_serial` from lendengine.`bf_flow_info` " +
                    "where `exec_status` = 'ERROR' " +
                    "AND `updated_at` between #{startTime,jdbcType=TIMESTAMP} AND #{endTime,jdbcType=TIMESTAMP})"
    })
    @Results(id = "accountMap", value = {
            @Result(column = "biz_serial", property = "bizSerial"),
    })
    List<TLendApply> selectBfErrorLendApplyList(@Param("startTime") Date startTime, @Param("endTime") Date endTime);
}
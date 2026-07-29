package cn.caijiajia.fundcore.mapper;

import feign.Param;
import org.apache.ibatis.annotations.Delete;

/**
 * @Description  清理百信银行process_info表和bf_flow_info表的历史数据
 * @Author zhuangyusong
 * @Date 2020/2/11 11:25 上午
 **/
    public interface AibankFundProcessInfoMapper {
        @Delete("select MAX(id) from aibankfund.bf_process_info where created_at <  curdate() - interval 2 month")
        Long getMaxIdFromAibankFundProcessInfo();

        @Delete("delete from aibankfund.bf_process_info where id < #{id} limit 1000")
        Long deleteAibankFundProcessInfo(@Param("id") String id);

//        @Delete("delete from aibankfund.bf_process_info where exec_status = 'SUCCESS' and  DATE_FORMAT(created_at,'%Y-%m-%d') = #{created_at}")
//        Long deleteAibankFundProcessInfo(@Param("execStatus") String execStatus);

    }

package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import cn.caijiajia.channelcore.dal.mybatis.dao.PipelineProcessInfoMapper;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessInfoPersistence;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineProcessPersistence;
/**
 * <strong>SyPipelineProcessInfo包装Dal类</strong>
 * @author shaowei.duan
 */
@Mapper
public interface PipelineProcessInfoWrapMapper extends PipelineProcessPersistence<PipelineProcessInfoPersistence>,PipelineProcessInfoMapper {

	@Select(" select * from sy_pipeline_process_info where max_times > handled_times and trigger_time > DATE_SUB(now(),INTERVAL 7 DAY) and trigger_time <= now() and exec_status in ('INIT','PAUSED') ")
	@ResultMap(" cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineProcessInfoWrapMapper.BaseResultMap ")
	List<PipelineProcessInfoPersistence> findPipelineExecutePageByAll () ;
	
	@Update(" update sy_pipeline_process_info set exec_status = #{execStatus,jdbcType=VARCHAR} "
			+ " , updated_at = now() , handled_times = handled_times + 1 , trigger_time = #{triggerTime}"
			+ " where id = #{processId} ")	
	int updateProcessExecStatusAndtriggerTime (@Param("processId")Long processId,
			@Param("execStatus")String execStatus,@Param("triggerTime")Date triggerTime);
	
	@Update(" update sy_pipeline_process_info set exec_status = #{execStatus,jdbcType=VARCHAR} "
			+ " , updated_at = now() "
			+ " where id = #{processId} ")	
	int updateProcessExecStatus (@Param("processId")Long processId,
			@Param("execStatus")String execStatus);
	
	/**
	 * <strong> 查询 task可执行的任务 </strong>
	 * @param serial
	 * @return
	 */
	@Select(" select * from sy_pipeline_process_info where biz_serial = #{serial,jdbcType=VARCHAR}"
			+ " and exec_status in ('INIT','PAUSED')")
	@ResultMap(" cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineProcessInfoWrapMapper.BaseResultMap ")
	PipelineProcessInfoPersistence findBySerialAndExecStatusExec(@Param("serial")String serial);
	
	@Update(" update sy_pipeline_process_info set exec_status = 'PAUSED' "
			+ " , updated_at = now(), trigger_time = now() "
			+ " where exec_status = 'RUNNING' and  created_at BETWEEN #{startTime,jdbcType=TIMESTAMP} and #{endTime,jdbcType=TIMESTAMP}")
	int updateRepairRunState(@Param("startTime")Date startTime , @Param("endTime")Date endTime);
	
	@Update(" update sy_pipeline_process_info set handled_times = 1 "
			+ " , updated_at = now(), trigger_time = now() "
			+ " where exec_status = 'PAUSED' and  created_at BETWEEN #{startTime,jdbcType=TIMESTAMP} and #{endTime,jdbcType=TIMESTAMP}")
	int updateRepairRetryHandled(@Param("startTime")Date startTime , @Param("endTime")Date endTime);
}

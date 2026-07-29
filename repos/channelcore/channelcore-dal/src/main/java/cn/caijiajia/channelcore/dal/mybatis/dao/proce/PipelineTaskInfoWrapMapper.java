package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import java.util.Date;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import cn.caijiajia.channelcore.dal.mybatis.dao.PipelineTaskInfoMapper;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineTaskInfoPersistence;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.PipelineTaskPersistence;
/**
 * <strong>SyPipelineProcessInfo包装Dal类</strong>
 * @author shaowei.duan
 */
@Mapper
public interface PipelineTaskInfoWrapMapper extends PipelineTaskPersistence<PipelineTaskInfoPersistence>
                                                                            ,PipelineTaskInfoMapper {

	@Update(" update sy_pipeline_task_info set exec_status = #{execStatus,jdbcType=VARCHAR} , updated_at = now()"
			+ " where id = #{taskId} ")
	int updateTaskExecStatus (@Param("taskId")Long taskId,
			@Param("execStatus")String execStatus);
	
	@Update(" update sy_pipeline_task_info set exec_status = #{execStatus,jdbcType=VARCHAR} , updated_at = now()"
			+ " , context_param = #{contextParam,jdbcType=VARCHAR} where id = #{taskId} ")
	int updateTaskExecStatusAndContextPar (@Param("taskId")Long taskId,
			@Param("execStatus")String execStatus , @Param("contextParam")String contextParam);
	
	/**
	 * <strong> 查询 task可执行的任务 </strong>
	 * @param serial
	 * @return
	 */
	@Select(" select * from sy_pipeline_task_info where biz_serial = #{serial,jdbcType=VARCHAR}"
			+ " and exec_status in ('INIT','PAUSED')")
	@ResultMap(" cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper.BaseResultMap ")
	PipelineTaskInfoPersistence findBySerialAndExecStatusExec(@Param("serial")String serial);

	/**
	 * <strong> 查询非DONE状态任务 </strong>
	 * @param bizKey
	 * @return
	 */
	@Select(" select * from sy_pipeline_task_info where biz_key = #{bizKey,jdbcType=VARCHAR}"
			+ " and exec_status in ('INIT','PAUSED','RUNNING') order by id desc limit 1 ")
	@ResultMap(" cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper.BaseResultMap ")
	PipelineTaskInfoPersistence findByBizKeyAndExecStatusExecNotDone(@Param("bizKey")String bizKey);

	/**
	 * <strong> 查询DONE状态任务 </strong>
	 * @param bizKey
	 * @return
	 */
	@Select(" select * from sy_pipeline_task_info where biz_key = #{bizKey,jdbcType=VARCHAR}"
			+ " and exec_status ='DONE' order by id desc limit 1 ")
	@ResultMap(" cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper.BaseResultMap ")
	PipelineTaskInfoPersistence findByBizKeyAndExecStatusExecDone(@Param("bizKey")String bizKey);


	/**
	 * <strong> 查询DONE状态任务 </strong>
	 * @param bizKey
	 * @return
	 */
	@Select(" select * from sy_pipeline_task_info where biz_key = #{bizKey,jdbcType=VARCHAR}"
			+ " order by id desc limit 1 ")
	@ResultMap(" cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper.BaseResultMap ")
	PipelineTaskInfoPersistence findByBizKey(@Param("bizKey")String bizKey);


	@Update(" update sy_pipeline_task_info set exec_status = 'PAUSED' "
			+ " , updated_at = now() "
			+ " where exec_status = 'RUNNING' and  created_at BETWEEN #{startTime,jdbcType=TIMESTAMP} and #{endTime,jdbcType=TIMESTAMP}")
	int updateRepairRunState(@Param("startTime")Date startTime , @Param("endTime")Date endTime);
}

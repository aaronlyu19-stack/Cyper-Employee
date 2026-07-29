package cn.caijiajia.loancore.springbatch.data;

import cn.caijiajia.loancore.springbatch.config.SpringBatchBeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class BatchJobDataRepo {
    public static final String SYS = "SYS";
    public static final String EMPTY = "";
    private static final String BATCH_INSERT = "INSERT INTO batch_job_data (no,job_name,job_instance_id,step_name, file_path ,data_keys ,process_status ,process_message ,host_info,jpa_version ,created_by,updated_by,shard_num,table_index,position,file_type,buck_name,file_size)"
            + " VALUES (?,?,?,?, ?,?, ?,?, ?,?, ?,?,?,?,?,?,?,?)";
    private static final String FIND_BY_JOB = "select * from  batch_job_data where job_instance_id=:jobInstanceId AND step_name=:stepName AND shard_num = :shardNum AND process_status in (:statusList) limit :size";

    private static final String TAKE = "update batch_job_data set process_status=:newStatus,host_info=:hostInfo where id=:id and process_status=:oldStatus AND shard_num=:shardNum";
    private static final String UPDATE_STATUS = "update batch_job_data set  process_status=:newStatus , process_message=:processMessage  , position = :position where id=:id and process_status=:oldStatus AND shard_num=:shardNum AND position<=:position";
    private static final String UPDATE_FILE_SIZE = "update batch_job_data set file_size=:fileSize where no = :no AND shard_num=:shardNum";
    @Autowired
    @Qualifier(SpringBatchBeanUtil.JDBC_TEMPLATE)
    private JdbcTemplate jdbcTemplate;


    public void batchInsert(List<BatchJobData> batJobData) {
        jdbcTemplate.batchUpdate(BATCH_INSERT, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement preparedStatement, int i) throws SQLException {
                BatchJobData item = batJobData.get(i);
                preparedStatement.setString(1, item.getNo());
                preparedStatement.setString(2, item.getJobName());
                preparedStatement.setLong(3, item.getJobInstanceId());
                preparedStatement.setString(4, item.getStepName());
                preparedStatement.setString(5, item.getFilePath());
                preparedStatement.setString(6, item.getDataKeys());
                preparedStatement.setString(7, item.getProcessStatus().name());
                preparedStatement.setString(8, item.getProcessMessage());
                preparedStatement.setString(9, EMPTY);
                preparedStatement.setLong(10, 0L);
                preparedStatement.setString(11, SYS);
                preparedStatement.setString(12, SYS);
                preparedStatement.setString(13, item.getShardNum());
                preparedStatement.setString(14, item.getTableIndex());
                preparedStatement.setLong(15, item.getPosition());
                preparedStatement.setString(16, item.getFileType());
                preparedStatement.setString(17, item.getBuckName());
                preparedStatement.setLong(18, item.getFileSize());
            }

            @Override
            public int getBatchSize() {
                return batJobData.size();
            }
        });
    }

    public List<BatchJobData> findByJobInstanceId(Long jobInstanceId, List<BatchJobProcessStatus> statuses, int size, String stepName, String shardNum) {
        NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue("jobInstanceId", jobInstanceId)
                .addValue("stepName", stepName)
                .addValue("size", size)
                .addValue("shardNum", shardNum)
                .addValue("statusList", statuses.stream().map(BatchJobProcessStatus::name).collect(Collectors.toList()));
        return namedParameterJdbcTemplate.query(FIND_BY_JOB, parameters, (rs, rowNum) -> {
            BatchJobData jobData = new BatchJobData();
            jobData.setId(rs.getLong("id"));
            jobData.setNo(rs.getString("no"));
            jobData.setJobName(rs.getString("job_name"));
            jobData.setJobInstanceId(rs.getLong("job_instance_id"));
            jobData.setStepName(rs.getString("step_name"));
            jobData.setFilePath(rs.getString("file_path"));
            jobData.setDataKeys(rs.getString("data_keys"));
            jobData.setProcessStatus(BatchJobProcessStatus.valueOf(rs.getString("process_status")));
            jobData.setProcessMessage(rs.getString("process_message"));
            jobData.setHostInfo(rs.getString("host_info"));
            jobData.setJpaVersion(rs.getLong("jpa_version"));
            jobData.setShardNum(rs.getString("shard_num"));
            jobData.setPosition(rs.getLong("position"));
            jobData.setFileType(rs.getString("file_type"));
            jobData.setBuckName(rs.getString("buck_name"));
            jobData.setFileSize(rs.getLong("file_size"));
            return jobData;
        });
    }

    public boolean takeData(Long id,
                            BatchJobProcessStatus oldStatus,
                            String hostInfo,
                            BatchJobProcessStatus newStatus,
                            String shardNum) {
        NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue("hostInfo", hostInfo)
                .addValue("id", id)
                .addValue("oldStatus", oldStatus.name())
                .addValue("newStatus", newStatus.name())
                .addValue("shardNum", shardNum);
        int update = namedParameterJdbcTemplate.update(TAKE, parameters);
        return update > 0;
    }

    public int updateDataStatus(Long id,
                                    BatchJobProcessStatus oldStatus,
                                    BatchJobProcessStatus newStatus,
                                    String message,
                                    String shardNum,
                                    Integer position) {
        NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("oldStatus", oldStatus.name())
                .addValue("newStatus", newStatus.name())
                .addValue("processMessage", message == null ? EMPTY : message)
                .addValue("position", position)
                .addValue("shardNum", shardNum);
        return namedParameterJdbcTemplate.update(UPDATE_STATUS, parameters);
    }

    public void updateFileSize(String no,
                               Long fileSize,
                               String shardNum) {
        NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue("no", no)
                .addValue("shardNum",shardNum)
                .addValue("fileSize", fileSize);
        namedParameterJdbcTemplate.update(UPDATE_FILE_SIZE, parameters);
    }

}

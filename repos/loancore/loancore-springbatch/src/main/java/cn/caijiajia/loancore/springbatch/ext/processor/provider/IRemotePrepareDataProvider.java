package cn.caijiajia.loancore.springbatch.ext.processor.provider;

import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.StepExecution;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Set;

public interface
IRemotePrepareDataProvider {

  void prepare(JobExecution jobExecution, Set<StepExecution> stepExecutions, String databaseName,JdbcTemplate jdbcTemplate);
}

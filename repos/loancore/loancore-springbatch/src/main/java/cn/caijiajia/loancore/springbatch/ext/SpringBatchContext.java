package cn.caijiajia.loancore.springbatch.ext;

import lombok.Getter;
import lombok.Setter;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobInstance;
import org.springframework.batch.core.StepExecution;

import java.util.Collection;

@Setter
@Getter
public class SpringBatchContext {
  private JobInstance lastJobInstance;
  private JobExecution jobExecution;
  private Collection<StepExecution> stepExecutions;
}

package cn.caijiajia.loancore.springbatch.data;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;

@Setter
@Getter
@Accessors(chain = true)
public class ProcessData <T,R>{
  /**
   * 业务日期
   */
  private Long batchJobDateId;
  private T readData;
  private R writeDate;
  private String shardNum;
  private Long position;
  private Long fileSize;
}

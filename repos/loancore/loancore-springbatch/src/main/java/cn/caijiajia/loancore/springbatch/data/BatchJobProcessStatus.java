package cn.caijiajia.loancore.springbatch.data;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum BatchJobProcessStatus {

  INIT("初始化"),
  PROCESSING("处理中"),
  DONE("完成"),
  ;

  private final String description;

}

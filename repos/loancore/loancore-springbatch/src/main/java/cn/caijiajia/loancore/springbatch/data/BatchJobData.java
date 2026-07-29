package cn.caijiajia.loancore.springbatch.data;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Setter
@Getter
@Accessors(chain = true)
public class BatchJobData {
  //数据主键
  private Long id;
  //业务主键
  private String no;
  //任务名称
  private String jobName;
  //任务实例ID
  private Long jobInstanceId;
  //任务实例ID
  private String stepName;
  //文件类型
  private String fileType;
  //桶名
  private String buckName;
  //文件路径
  private String filePath;
  //业务表ID
  private String dataKeys;
  //处理状态
  private BatchJobProcessStatus processStatus;
  //处理结果
  private String processMessage;
  //服务器信息
  private String hostInfo;
  //jpa版本号
  private Long jpaVersion;
  //创建人
  private String createdBy;
  //更新人
  private String updatedBy;
  //创建时间
  private LocalDateTime createdAt;
  //更新时间
  private LocalDateTime updatedAt;
  //分片键
  private String shardNum;
  //文件读取位置
  private Long position;
  //文件总行数
  private Long fileSize;
  //表标识
  private String tableIndex;
}

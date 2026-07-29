package cn.sunline.cls.own.batch.tools;

import cn.sunline.common.service.SystemStatusService;
import cn.sunline.common.service.structure.SystemStatus;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;

public class MockSystemStatusService implements SystemStatusService {
  private Logger logger = LoggerFactory.getLogger(getClass());

  private SystemStatus status;

  public void setSystemStatus(Date bizDate, Date batchDate, Date lastBatchDate){
    this.status = new SystemStatus(bizDate, batchDate, lastBatchDate);
  }

  public void setStatus(SystemStatus status) {
    this.status = status;
  }

  @Override
  public SystemStatus getSystemStatus(String org) {
    log();
    return status;
  }

  @Override
  public SystemStatus getSystemStatus() {
    log();
    return status;
  }

  @Override
  public String clearCache() {
    return null;
  }

  private void log(){
    logger.info("getSystemStatus bizDate={} bizDateTime={} batchDate={} batchDateTime={} lastBatchDate={}", status.getBizDate(),
        status.getBizDateTime(),status.getBatchDate(),status.getBatchDateTime(),status.getLastBatchDate());
  }

}
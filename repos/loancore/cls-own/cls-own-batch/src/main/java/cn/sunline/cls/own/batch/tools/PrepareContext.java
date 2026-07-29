package cn.sunline.cls.own.batch.tools;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.own.batch.utils.SpringTargetBeanUtils;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import cn.sunline.common.service.SystemStatusService;
import org.apache.commons.lang.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.Date;

/**
 * 测试环境和单元测试用.
 * 生产环境不能用.
 */
@Service
public class PrepareContext {
  Logger logger = LoggerFactory.getLogger(this.getClass());
  @Autowired
  private BatchStatusFacility batchFacility;
  @Autowired
  private SystemStatusService systemStatusService;

  public void prepare(Date cutday){
    KC.threadLocal.setUserId(Constants.USER_ID);
    KC.threadLocal.setCurrentOrg(Constants.ORG);
    MockSystemStatusService serviceMock = new MockSystemStatusService();
    serviceMock.setSystemStatus(cutday,DateUtils.addDays(cutday,-1), DateUtils.addDays(cutday,-2));
    setSystemStatusService(serviceMock);
    logger.info("shouldProcess {}", batchFacility.shouldProcess(cutday));
  }

  public void clear(){
    setSystemStatusService(systemStatusService);
  }

  private void setSystemStatusService(SystemStatusService service){
    Object target = SpringTargetBeanUtils.getTarget(batchFacility);
    Field field = ReflectionUtils.findField(BatchStatusFacility.class, "systemStatusService");
    field.setAccessible(true);
    ReflectionUtils.setField(field,target,service);
    ReflectionUtils.setField(field,batchFacility,service);
    batchFacility.refreshSystemStatus();
    batchFacility.refreshSystemStatus(Constants.ORG);
    batchFacility.getSystemStatus(Constants.ORG);

  }
}

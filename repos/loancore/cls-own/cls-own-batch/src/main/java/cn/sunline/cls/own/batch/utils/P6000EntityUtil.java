package cn.sunline.cls.own.batch.utils;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

@Service
public class P6000EntityUtil {
  @PersistenceContext(unitName = "default")
  protected EntityManager em;

  @Autowired
  private LoanCoreAppConfig loanCoreAppConfig;

  /**
   * 持久化实体.
   */
  public void flushEntity(){
    if(loanCoreAppConfig.getDailyJobCfgBo().getFlushEntity()){
        em.flush();
    }
  }

  /**
   * 日切预处理
   */
  public void preCutDayFlushEntity(){
    if(loanCoreAppConfig.getDailyJobCfgBo().getPreCutDayFlushEntity()){
      em.flush();
    }
  }

  /**
   * 出息费通知外部系统
   */
  public void P6090IntFeeNoticeFlushEntity(){
    if(loanCoreAppConfig.getDailyJobCfgBo().isP6090IntFeeNoticeFlushEntity()){
      em.flush();
    }
  }

  /**
   * 出息费通知外部系统
   */
  public void P6095IntFeeNoticeFlushEntity(){
    if(loanCoreAppConfig.getDailyJobCfgBo().isP6095UpdateCutDayFlag()){
      em.flush();
    }
  }
  /**
   * 账单制账单处理
   */
  public void w6001StmtProcFlushEntity(){
    if(loanCoreAppConfig.getDailyJobCfgBo().isW6001StmtProcFlushEntity()){
      em.flush();
    }
  }

  /**
   * 非数禾出息类借据处理
   */
  public void p3100StatTermFlushEntity(){
    if(loanCoreAppConfig.getDailyJobCfgBo().isP3100StatTermFlushEntity()){
      em.flush();
    }
  }

  public void reconFileFlushEntity(){
    if(loanCoreAppConfig.getDailyJobCfgBo().isReconFileFlushEntity()){
      em.flush();
    }
  }

  public void p5000PenAcruNoticeFlushEntity(){
    if(loanCoreAppConfig.getDailyJobCfgBo().isP5000PenAcruNoticeFlushEntity()){
      em.flush();
    }
  }

  public void p5000PenAcruFillUpFlushEntity(){
    if(loanCoreAppConfig.getDailyJobCfgBo().isP5000PenAcruFillUpFlushEntity()){
      em.flush();
    }
  }
}

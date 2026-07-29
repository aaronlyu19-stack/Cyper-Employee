package cn.sunline.cls.base.facility.monitor;

public enum MonitorErrType {
  STATUS_NOT_MATCH_UNPAID("剩余待还0状态未结清"),
  BAL_NONE_EQ("余额成分不平分期笔数"),
  ;

  private MonitorErrType(String msg){
    this.message = msg;
  }

  private String message;
}

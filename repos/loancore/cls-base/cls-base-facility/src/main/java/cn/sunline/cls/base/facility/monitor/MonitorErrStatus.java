package cn.sunline.cls.base.facility.monitor;

public enum MonitorErrStatus {
  INIT("初始"),
  DONE("完结"),
  ;

  private MonitorErrStatus(String msg){
    this.message = msg;
  }

  private String message;
}

package cn.sunline.cls.base.facility.monitor;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;

@AppConf
public class MonitorAppConf {

  @ConfElement(name = "loancore_monitor_switch")
  private Boolean monitorSwitch = true;

  public Boolean getMonitorSwitch() {
    return monitorSwitch;
  }

  public void setMonitorSwitch(Boolean monitorSwitch) {
    this.monitorSwitch = monitorSwitch;
  }
}

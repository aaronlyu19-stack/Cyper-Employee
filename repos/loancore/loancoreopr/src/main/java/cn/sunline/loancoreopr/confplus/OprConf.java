package cn.sunline.loancoreopr.confplus;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;

@AppConf
public class OprConf {

  @ConfElement(name = "loancoreopr_push_product_flag")
  private Boolean pushProductFlag = true;

  public Boolean getPushProductFlag() {
    return pushProductFlag;
  }
}

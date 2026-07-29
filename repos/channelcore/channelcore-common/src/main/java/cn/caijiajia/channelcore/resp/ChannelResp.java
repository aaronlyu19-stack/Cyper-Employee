package cn.caijiajia.channelcore.resp;

import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Getter
@Accessors(chain = true)
public class ChannelResp {
  private String code = RespChannelCoreCode.SUCCESS.getCode();

  private String message = RespChannelCoreCode.SUCCESS.getMsg();

  private String transDate;

  private String charSet;

  private String version;

  private String data;

  private String sign;

  private String key;
}

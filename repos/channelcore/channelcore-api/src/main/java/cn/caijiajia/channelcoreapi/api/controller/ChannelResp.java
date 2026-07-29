package cn.caijiajia.channelcoreapi.api.controller;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Getter
@Accessors(chain = true)
public class ChannelResp {
  private Integer code;

  private String message;

  private String transDate;

  private String charSet;

  private String version;

  private String data;

  private String sign;

  private String key;
}

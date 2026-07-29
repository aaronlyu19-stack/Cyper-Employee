package cn.caijiajia.channelcoreapi.api.controller;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * @author xiayu
 */
@Setter
@Getter
public class ChannelRequest {

  private String transDate;

  private String charSet;

  private String version;

  @NotBlank(message = "业务参数")
  private String data;

  private String sign;

  private String key;

  @NotBlank(message = "渠道非空")
  private String channel;
}

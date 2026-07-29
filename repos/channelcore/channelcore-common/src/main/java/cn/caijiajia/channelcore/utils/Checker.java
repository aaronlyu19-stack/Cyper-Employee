package cn.caijiajia.channelcore.utils;

import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;


/**
 * @author xiayu
 */
public class Checker {

  public static void checkFalseThrowSeverException(boolean flag, ChannelBusinessErrorEnum channelBusinessErrorEnum, String message) {
    if (flag) {
      throw new CjjServerException(channelBusinessErrorEnum.getInnerCode(), message);
    }
  }
  public static void checkFalseThrowSeverException(boolean flag, ChannelBusinessErrorEnum channelBusinessErrorEnum) {
    checkFalseThrowSeverException(flag, channelBusinessErrorEnum, channelBusinessErrorEnum.getMsg());
  }

  public static void checkFalseThrowSeverException(boolean flag) {
    checkFalseThrowSeverException(flag, ChannelBusinessErrorEnum.SERVICE_ERROR);
  }

  public static void checkTrueThrowSeverException(boolean flag, ChannelBusinessErrorEnum channelBusinessErrorEnum, String message) {
    if (!flag) {
      throw new CjjServerException(channelBusinessErrorEnum.getInnerCode(), message);
    }
  }

  public static void checkTrueThrowSeverException(boolean flag, ChannelBusinessErrorEnum channelBusinessErrorEnum) {
    checkTrueThrowSeverException(flag, channelBusinessErrorEnum, channelBusinessErrorEnum.getMsg());
  }

  public static void checkTrueThrowSeverException(boolean flag) {
    checkTrueThrowSeverException(flag, ChannelBusinessErrorEnum.SERVICE_ERROR);
  }

  public static void checkFalseThrowClientException(boolean flag, ChannelBusinessErrorEnum channelBusinessErrorEnum, String message) {
    if (flag) {
      throw new CjjClientException(channelBusinessErrorEnum.getInnerCode(), message);
    }
  }

  public static void checkFalseThrowClientException(boolean flag, ChannelBusinessErrorEnum channelBusinessErrorEnum) {
    checkFalseThrowClientException(flag, channelBusinessErrorEnum, channelBusinessErrorEnum.getMsg());
  }

  public static void checkFalseThrowClientException(boolean flag) {
    checkFalseThrowClientException(flag, ChannelBusinessErrorEnum.CLIENT_ERROR);
  }

  public static void throwClientException(ChannelBusinessErrorEnum channelBusinessErrorEnum, String msg) {
    throw new CjjClientException(channelBusinessErrorEnum.getInnerCode(), msg);
  }

  public static void throwClientException(ChannelBusinessErrorEnum channelBusinessErrorEnum) {
    throw new CjjClientException(channelBusinessErrorEnum.getInnerCode(), channelBusinessErrorEnum.getMsg());
  }
  public static void throwSeverException(ChannelBusinessErrorEnum channelBusinessErrorEnum) {
    throw new CjjServerException(channelBusinessErrorEnum.getInnerCode(), channelBusinessErrorEnum.getMsg());
  }

  public static void throwSeverException(ChannelBusinessErrorEnum channelBusinessErrorEnum, String msg)  {
    throw new CjjServerException(channelBusinessErrorEnum.getInnerCode(), msg);
  }

  public static CjjServerException newSeverException(ChannelBusinessErrorEnum channelBusinessErrorEnum, String msg)  {
    return new CjjServerException(channelBusinessErrorEnum.getInnerCode(), msg);
  }
  public static CjjServerException newSeverException(ChannelBusinessErrorEnum channelBusinessErrorEnum)  {
    return new CjjServerException(channelBusinessErrorEnum.getInnerCode(), channelBusinessErrorEnum.getMsg());
  }
  public static CjjServerException newSeverException(ChannelBusinessErrorEnum channelBusinessErrorEnum,  Exception e)  {
    return new CjjServerException(channelBusinessErrorEnum.getInnerCode(), channelBusinessErrorEnum.getMsg(),e);
  }

  public static CjjServerException newSeverException(ChannelBusinessErrorEnum channelBusinessErrorEnum,  String msg, Exception e)  {
    return new CjjServerException(channelBusinessErrorEnum.getInnerCode(), msg,e);
  }
  public static CjjClientException newClientException(String msg)  {
    return new CjjClientException(ChannelBusinessErrorEnum.PARAM_ERROR.getInnerCode(), msg);
  }
}

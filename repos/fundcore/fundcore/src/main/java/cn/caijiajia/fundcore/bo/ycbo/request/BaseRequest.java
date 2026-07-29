package cn.caijiajia.fundcore.bo.ycbo.request;

import lombok.Getter;
import lombok.Setter;

/**
 * 粤财请求报文基础类
 *
 * @Author wangjingyuan
 * @Date 2019-04-09 11:21
 * @Version 1.0
 **/
@Getter
@Setter
public class BaseRequest<T> {

    /**
     * 应用编码
     */
    private String appId;

    /**
     * 时间戳，单位：毫秒
     */
    private String timestamp;

    /**
     * 数字签名
     */
    private String sign;

    /**
     * 业务参数
     */
    private T data;


}

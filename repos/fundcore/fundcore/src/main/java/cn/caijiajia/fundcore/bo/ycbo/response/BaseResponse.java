package cn.caijiajia.fundcore.bo.ycbo.response;

import lombok.Getter;
import lombok.Setter;

/**
 * 粤财返回报文基础类
 *
 * @Author wangjingyuan
 * @Date 2019-04-09 11:22
 * @Version 1.0
 **/
@Getter
@Setter
public class BaseResponse<K> {

    /**
     * 响应码
     */
    private String rspCode;

    /**
     * 响应描述
     */
    private String rspMsg;

    /**
     * 时间戳
     */
    private String timestamp;

    /**
     * 签名
     */
    private String sign;

    /**
     * 验签结果
     */
    private String verify;
    /**
     * 业务数据
     */
    private K data;
}

package cn.caijiajia.channelcoreapi.integration.riskbizcore.feignclient;

import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * http://wiki.caijj.net/pages/viewpage.action?pageId=164579280
 *
 * @author shaowei.duan
 */
@Getter
@Setter
@ToString
public class AuditApiReq {
    /**
     * 用户id
     **/
    private String uid;
    /**
     * 业务场景
     */
    private String bizType;
    /**
     * 请求流水号
     **/
    private String bizSerial;
    /**
     * 业务场景（准入：admit OR 授信：apply）
     **/
    private String scene;
    /**
     * 渠道
     **/
    private String channel;
    /**
     * 手机号
     **/
    private String mobile;
    /**
     * 身份证
     **/
    private String identificationNo;
    /**
     * 撞库时间
     **/
    private Long auditTime;
    /**
     * 撞库扩展参数
     */
    private JSONObject facts;

}

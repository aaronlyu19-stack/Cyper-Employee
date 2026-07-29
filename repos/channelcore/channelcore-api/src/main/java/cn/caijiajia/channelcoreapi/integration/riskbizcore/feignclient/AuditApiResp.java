package cn.caijiajia.channelcoreapi.integration.riskbizcore.feignclient;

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
public class AuditApiResp {
    /**
     * 请求结果
     **/
    private String result;
    /**
     * 业务场景
     */
    private String bizType;
    /**
     * 业务流水号
     **/
    private String bizSerialNo;
    /**
     * 说明
     **/
    private String desc;
    /**
     * 风险准入结果
     **/
    private AuditApiOut outs;


}

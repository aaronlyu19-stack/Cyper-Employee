package cn.caijiajia.channelcoreapi.domain.riskbizcore;

import cn.caijiajia.channelcoreapi.integration.riskbizcore.feignclient.AuditRealNameAuthentiReq;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 风险-实名认证对象
 *
 * @author liuchenglong
 * @date 2025-08-13 16:28
 */
@Data
@Accessors(chain = true)
public class RiskRealNameBO {
    /**
     * 姓名
     **/
    private String name;
    /**
     * 手机号
     **/
    private String mobile;
    /**
     * 身份证号
     **/
    private String idNo;
    /**
     * 身份证-正面
     **/
    private AuditRealNameAuthentiReq.ImageInfoReq idFront;
    /**
     * 身份证-背面
     **/
    private AuditRealNameAuthentiReq.ImageInfoReq idBack;
    /**
     * 活体-大头照
     **/
    private AuditRealNameAuthentiReq.ImageInfoReq liveNess;
    /**
     * 流水号
     **/
    private String bizSerialNo;
    /**
     * 身份证手机号合并md5
     **/
    private String uid;
    /**
     * 渠道
     **/
    private String channel;
}

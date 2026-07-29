package cn.caijiajia.channelcore.difference.yqg.entity;

import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * <pre>
 * 洋钱罐请求体
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/18
 */
@Getter
@Setter
public class YqgRequest implements Serializable {

    private static final long serialVersionUID = 553551071678808749L;
    /**
     * appId（平台为各机构分配的AppId，对接时提供）
     * （机构方必传，平台方不传）
     */
    private String appId;
    /**
     * 请求签名
     */
    private String sign;
    /**
     * 请求方法
     */
    private String method;
    /**
     * 时间戳，精确到毫秒
     */
    private String timestamp;
    /**
     * 请求方法体
     */
    private JSONObject data;
    /**
     * 环境变量(测试用)
     */
    private String profile;
}

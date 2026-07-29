package cn.caijiajia.channelcoreapi.domain.creditcore;

import java.util.Map;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 资信服务BO
 * 
 * @author shaowei.duan
 * @date 2025-06-26
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CreditDataCollectBO {
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 数据采集标识
     */
    private String dataId;
    /**
     * 新增请求流水号
     */
    private String requestId;
    /**
     * 资信名称
     */
    private String creditName;
    /**
     * 资信供应商
     */
    private String supplier;
    /**
     * 资信采集状态
     */
    private String collectStatus;
    /**
     * 资信数据
     */
    private Map<String, Object> data;
    /**
     * 响应码
     */
    private ResponseEnum code;
    /**
     * 响应信息
     */
    private String msg;
    /**
     * 版本
     */
    private String version;
    /**
     * 请求的资信
     */
    private String requestCreditName;
    /**
     * 新人行特征加工引擎结果
     */
    @ApiModelProperty(name = "newData", value = "新人行特征加工引擎结果")
    private Map<String, Object> newData;
}

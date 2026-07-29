package cn.caijiajia.channelcore.components.domain.contract;

import cn.caijiajia.channelcore.components.common.ResponseEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 协议回灌业务对象
 *
 * @author xiayu
 * @date 2025-11-12
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ContractRechargeBO {
    /**
     * 流水号
     */
    private String bizSerial;
    /**
     * 桶名
     */
    private String bucketName;
    /**
     * 文件路径
     */
    private String contractPath;
    /**
     * 资方文件名
     */
    private String fundFileName;
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 模板编码
     */
    private String templateCode;
    /**
     * 路径
     */
    private String filePath;
    /**
     * 协议状态
     */
    private String contractStatus;
    /**
     * 是否回灌
     */
    private Boolean secondSign;
    /**
     * 协议签章状态
     */
    private String status;
    /**
     * 响应码
     */
    private ResponseEnum code;

    /**
     * 响应信息
     */
    private String msg;
    
}

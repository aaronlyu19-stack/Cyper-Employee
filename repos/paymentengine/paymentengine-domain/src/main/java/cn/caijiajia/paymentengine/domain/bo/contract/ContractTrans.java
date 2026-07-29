package cn.caijiajia.paymentengine.domain.bo.contract;

import cn.caijiajia.paymentengine.common.enums.ContractStatusEnum;
import lombok.*;

import java.util.Date;

/**
 * 绑卡协议流水
 * @description: 绑卡协议流水
 * @author: wuqingwu
 * @create: 2024/07/01 17:01
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractTrans {

    /**
     * 绑卡交易流水号
     */
    private String transSerial;

    /**
     * 协议生成流水号
     */
    private String contractSerial;

    /**
     * 用户标识
     */
    private String uid;

    /**
     * 卡号
     */
    private String cardNo;
    /**
     * 卡id
     */
    private String cardId;
    /**
     * 卡所属渠道
     */
    private String channel;

    /**
     * 身份证号
     */
    private String certificateNo;

    /**
     * 协议主场景编码
     */
    private String sceneType;

    /**
     * 协议子场景编码
     */
    private String scenePeriod;

    /**
     * 协议签署时间
     */
    private Date authTime;

    /**
     * 协议生成模板编码列表
     */
    private String templateCodes;

    /**
     * 是否阻塞流程，0：不阻塞，1：阻塞
     */
    private Boolean blocked;

    /**
     * 协议生成状态
     */
    private ContractStatusEnum contractStatus;

    /**
     * 是否已推送客户中心
     */
    private Boolean notifyResult;

    /**
     * 扩展参数
     */
    private ContractExtInfo extInfo;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;


    /**
     * 获取对象
     * @return 扩展对象
     */
    public ContractExtInfo fetchExtInfo() {
        if (extInfo == null) {
            extInfo = ContractExtInfo.deepClone(null);
        }
        return extInfo;
    }
}

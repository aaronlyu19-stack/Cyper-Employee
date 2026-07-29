package cn.caijiajia.paymentengine.domain.bo.contract;

import lombok.*;

import java.util.Date;
import java.util.Map;

/**
 * 绑卡协议
 * @description:
 * @author: wuqingwu
 * @create: 2024/07/02 11:23
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardContractBo {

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
     * 卡id
     */
    private String cardId;
    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 身份证号
     */
    private String certificateNo;

    /**
     * 绑卡来源渠道
     */
    private String cardChannel;


    /**
     * 是否已实名
     */
    private Boolean realNameFinished;

//    /**
//     * 协议主场景编码
//     */
//    private String sceneType;
//
//    /**
//     * 协议子场景编码
//     */
//    private String scenePeriod;

//    /**
//     * 协议签署时间
//     */
//    private Date authTime;
//
//    /**
//     * 协议生成模板编码列表
//     */
//    private String templateCodes;

//    /**
//     * 是否阻塞流程，0：不阻塞，1：阻塞
//     */
//    private Boolean blocked;
//
//    /**
//     * 协议生成状态
//     */
//    private String contractStatus;

//    /**
//     * 推送客户中心状态
//     */
//    private String notifyResult;

    /**
     * 扩展参数
     */
    private Map<String, Object> extInfo;
}

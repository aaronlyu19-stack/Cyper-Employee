package cn.caijiajia.lendengine.common.preloan;

import lombok.*;

/**
 * 神策 ：借款异常消息推送
 *
 * @author: 郭永康
 * @date 2024-04-23 15:15
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendExceptionMsg {

    /** 借款异常错误码*/
    private Integer errorCode;

    /** 借款异常原信息*/
    private String sourceMsg;

    /** 借款异常替换信息*/
    private String replaceMsg;

    /** 原异常信息 developermessage*/
    private String rawMsg;

    /** 借款异常r_i*/
    private String requestId;

    /** 借款异常用户UID*/
    private String uid;

    /** 借款异常调用接口 requestApi*/
    private String requestApi;

    /** 借款异常类型*/
    private String exceptionType;

    /** 借款异常接口 requestUri*/
    private String exceptionMethod;

    /** 借款场景 */
    private String lendScene;

    /** 资产类型	*/
    private String assetsType;

    /** 业务类型	*/
    private String businessType;

    /** 拦截阶段 */
    private String interceptPhase;

    /** 资方bank */
    private String bank;

    /** 资方assetId */
    private String assetId;
}


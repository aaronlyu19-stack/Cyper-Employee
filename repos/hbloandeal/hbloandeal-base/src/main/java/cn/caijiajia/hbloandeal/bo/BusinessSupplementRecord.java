package cn.caijiajia.hbloandeal.bo;

import lombok.*;

/**
 * @Author: gyk
 * @Description: 借款3.0业务补件项记录
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusinessSupplementRecord {

    /** 用户ID */
    private String uid;

    /** 新旧借款流程 */
    private String processes;

    /** 借款生命周期 */
    private String loanLifeToken;

    /** 请求流水 */
    private String reqId;

    /** 账户类型 '轻'/'重'/'未知'*/
    private String accountType;

    /** 是否执行协议半屏弹窗*/
    private String needExecuteAgreement;

    /** 进入人脸识别次数*/
    private Integer enTerFaceIdentityTimes;

    /** 完成人脸识别次数*/
    private Integer completeFaceIdentityTimes;

    /** 进入投保流程次数*/
    private Integer enTerOpenAccountTimes;

    /** 完成投保流程次数*/
    private Integer completeOpenAccountTimes;


    /** 进入人脸识别次数*/
    private Integer enterMobileChangeTimes;

    /** 完成人脸识别次数*/
    private Integer completeMobileChangeTimes;


    /** 开户状态*/
    private String openStatus;

    /** 是否执行后置补件*/
    private String needExecutePostSupplement;

    /** 是否成功提交借款*/
    private String needExecuteSubmitLoan;

    /** 异常场景原因*/
    private String exceptionSceneReason;

    /** 记录创建时间*/
    private String createdAt;

    /** 记录更新时间*/
    private String updatedAt;

}

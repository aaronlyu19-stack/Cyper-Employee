package cn.caijiajia.customercenter.base.msg;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

/**
 * 进件申请提交消息
 *
 * @author 黄昊
 * @date 2024/5/20 2:04 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApplyCompleteMsg {


    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 进件申请流水号
     */
    private String lawId;

    /**
     * 申请渠道
     */
    private String applyChannel;

    /**
     * 进件申请提交时间
     */
    private Date applyCompleteAt;

    /**
     * 决策信息
     */
    private String decisionInfo;

    /**
     * 绑定卡类型
     */
    private String bindCardType;

    /**
     * 信用类型
     */
    private String creditType;

    /**
     * 姓名
     */
    private String name;
    /**
     * 身份证-身份证号
     */
    private String identificationNo;

    /**
     * 手机号码
     */
    private String mobile;

    /**
     * 审核手机号码
     */
    private String auditMobile;

    /**
     * 进件模板
     */
    private String template;

    /**
     * 扩展信息
     */
    private Map<String, Object> extInfo;

    /**
     * 是否跳过手机号校验
     */
    private Boolean mobileVerifySkipped;

    /**
     * 消息发送时间
     */
    private Date msgSendAt;

    /**
     * 贷前授信场景
     */
    private String lbScene;

    /**
     * 产品类型
     */
    private String product;


}

package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 授信许可响应结果
 *
 * @Author wangjingyuan
 * @Date 2019-10-25 19:16
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditAccessResult implements IBaseResult {
    /**
     * spdb影像密文信息
     */
    private String identityId;
    /**
     * 状态
     */
    private StatusEnum status;

    /**
     * 是否已授信
     */
    private Boolean isAlreadyCredit;

    /**
     * 状态码
     */
    private String retCode;

    /**
     * 描述信息
     */
    private String retMsg;

    /**
     * 准入类型：
     * 0：在资方未授信，需走授信
     * 1：从还呗侧推送资方已授信，直接进入复贷流程
     * 2：针对用户从别的渠道，在资方已授信，我方直接获取额度
     */
    private Integer accessType;


    /**
     * 是否准入
     * 0-否  1-是
     */
    private String access;

    /**
     * 账户是否绑定
     * 0-否  1-是
     */
    private String accountBind;

    /**
     * userStu
     * 0未开户 1 已开户 2申请中 3申请失败
     */
    private String userStu;

    /**
     * 申请流水号
     * 穿流程流水号(贷前流程)
     */
    private String applyNo;

    /**
     * 人脸照片大小
     */
    private String faceImgSize;

    /**
     * 身份证正面照片大小
     */
    private String ocrFrontImgSize;
    /**
     * 身份证反面照片大小
     */
    private String ocrBackImgSize;

    /**
     * 接口响应是否超时
     */
    private Boolean isTimeOut = false;

    /**
     * 上游准入流水号
     */
    private String accessSerialNo;
    /**
     * 资方准入流水号
     */
    private String fundSerialNo;
}

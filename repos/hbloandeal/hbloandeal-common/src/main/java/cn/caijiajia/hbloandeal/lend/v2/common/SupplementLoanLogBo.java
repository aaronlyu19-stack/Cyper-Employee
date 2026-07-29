package cn.caijiajia.hbloandeal.lend.v2.common;

import lombok.*;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;

@Slf4j
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplementLoanLogBo {

    private String uid;

    private String cjjId;

    private String osTyp;

    private String innVer;

    /**
     * 补件场景
     */
    private String suppScene;

    /**
     * 是否需要补 通讯录，0-否，1-强制补，2-尝试补
     */
    private String phonelistSupp;

    /**
     * 是否需要补 人脸，0-否，1-强制补，2-尝试补
     */
    private String phoSupp;

    /**
     * 是否需要补 身份证，0-否，1-强制补，2-尝试补
     */
    private String idtSupp;

    /**
     * 是否需要补 个人信息，0-否，1-强制补，2-尝试补
     */
    private String infoSupp;

    /**
     * 是否需要补 联系人，0-否，1-强制补，2-尝试补
     */
    private String contactSupp;

    /**
     * 是否需要补 动码，0-否，1-强制补，2-尝试补
     */
    private String codeSupp;

    /**
     * 强制补联系人 待补充个数
     */
    private Integer contactSuppForceNo;

    /**
     * 尝试补联系人 待补充个数
     */
    private Integer contactSuppOptionalNo;

    /**
     * 个人信息补充列表
     */
    private String infSuppContent;

    /**
     * 通讯录 补件完成时间
     */
    private Date phoneListSuppTime;

    /**
     * 人脸 补件完成时间
     */
    private Date phoSuppTime;

    /**
     * 身份证 补件完成时间
     */
    private Date idtSuppTime;

    /**
     * 个人信息 补件完成时间
     */
    private Date infoSuppTime;

    /**
     * 联系人 补件完成时间
     */
    private Date contactSuppTime;

    /**
     * 动码 补件完成时间
     */
    private Date codeSuppTime;

    /**
     * 个人信息提交列表
     */
    private String infSubmit;

    /**
     * 尝试补联系人实际提交个数
     */
    private Integer contactSubmitNo;

    /**
     * 补件完成时间
     */
    private Date suppTime;

    /**
     * 通讯录补件是否默认跳过标识
     */
    private String phonelistPassFlag;

    /**
     * 人脸补件是否默认跳过标识
     */
    private String phoPassFlag;

    /**
     * 身份证补件是否默认跳过标识
     */
    private String idtPassFlag;

    /**
     * 个人信息补件是否默认跳过标识
     */
    private String infoPassFlag;

    /**
     * 联系人补件是否默认跳过标识
     */
    private String contactPassFlag;

    /**
     * 贷中补件唯一标识
     */
    private String loanSupplementUniqueId;

    /**
     * 借款生命周期
     */
    protected String loanLifeToken;

    /**
     * 借款阶段
     */
    private String supplementLendStep;

    /**
     * 补件轻重类型
     */
    private String accountType;

    /**
     * 豁免跳过补件项
     */
    private String exemptSuppItem;


}

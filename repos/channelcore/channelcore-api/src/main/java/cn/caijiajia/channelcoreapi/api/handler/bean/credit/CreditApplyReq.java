package cn.caijiajia.channelcoreapi.api.handler.bean.credit;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

import com.alibaba.fastjson.annotation.JSONField;
import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyBusinessType;
import cn.caijiajia.channelcoreapi.domain.credit.ContactInfo;
import cn.caijiajia.channelcoreapi.domain.credit.DeviceInfo;
import cn.caijiajia.channelcoreapi.domain.credit.FaceInfo;
import cn.caijiajia.channelcoreapi.domain.credit.IdentificationInfo;
import cn.caijiajia.channelcoreapi.domain.credit.LbsInfo;
import cn.caijiajia.channelcoreapi.domain.credit.UserBaseInfo;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 进件申请请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CreditApplyReq extends BaseReq {

    private static final long serialVersionUID = 6324356362979901170L;
    /**
     * 渠道用户id
     */
    @NotBlank(message = "渠道用户id不能为空")
    private String cuid;
    /**
     * 渠道授信流水号
     */
    @NotBlank(message = "渠道授信流水号不能为空")
    private String channelCreditApplySerial;
    /**
     * 用户基本信息
     */
    @Valid
    private UserBaseInfo userBaseInfo;
    /**
     * 身份证信息
     */
    @Valid
    private IdentificationInfo identificationInfo;
    /**
     * 人脸信息
     */
    private FaceInfo faceInfo;
    /**
     * 联系人信息
     */
    @Valid
    private ContactInfo contactInfo;
    /**
     * 定位信息
     */
    private LbsInfo lbsInfo;
    /**
     * 设备信息
     */
    private DeviceInfo deviceInfo;
    /**
     * 渠道个性化扩展参数
     */
    private CreditApplyChannelExtendFacts creditApplyExtendFacts;
    /**
     * tradengine 审核类型
     * <p>
     * 融担业务需要传“RISK_AND_SAVE”
     */
    private String auditType;
    /**
     * 渠道需要ocr标记
     */
    private Indicator channelOcrFlag;
    /**
     * 授信提交日期
     * yyyy-MM-dd HH:mm:ss
     * 文件网关需要
     */
    private LocalDateTime creditSubmitTime;
    /**
     * 风险审核业务类型
     */
    private CreditApplyBusinessType creditApplyBusinessType;
    /**
     * 授信申请金额
     */
    private Integer amount;
    /**
     * 是否进行进件撞库
     **/
    private Indicator creditAccess;

    /**
     * 渠道授信ID
     */
    private String channelAccountId;

    /**
     * <pre>
     * 渠道扩展输入项
     * </pre>
     *
     * @author wangtaotao
     * @date 2025/1/13
     */
    @Getter
    @Setter
    @ToString
    public static class CreditApplyChannelExtendFacts implements Serializable {
        private static final long serialVersionUID = 8733236554658366702L;

        /**
         * api_appen_audit_ppd_credit_score ppd授信分
         */
        @JSONField(name = "api_appen_audit_ppd_credit_score")
        private String auditPpdCreditScore;

        /**
         * api_appen_audit_bryc_pid 百融 pid
         */
        @JSONField(name = "api_appen_audit_bryc_pid")
        private String auditBrycPid;

        /**
         * agentId [百融]二级渠道id
         */
        private String agentId;

        /**
         * agentName [百融]二级渠道名称
         */
        private String agentName;

        /**
         * r_channelcore_r_audit_apply_vivo_blue_score_v4 vivo进件提交小蓝分组
         */
        @JSONField(name = "api_appen_audit_bryc_pid")
        private String auditApplyVivoBlueScoreV44;

        /**
         * r_channelcore_r_audit_loan_vivo_blue_score_v4 vivo借款提交小蓝分组
         */
        @JSONField(name = "r_channelcore_r_audit_loan_vivo_blue_score_v4")
        private String auditLoanVivoBlueScoreV4;
        /**
         * 资信数据保存
         */
        private Map<String, Object> creditCoreData;
        /**
         * 渠道个性化数据
         */
        private Map<String, Object> channelParam;

        /**
         * 授信申请金额
         */
        private Integer creditApplyAmount;

        /**
         * ksqb用户分
         */
        @JSONField(name = "r_channelcore_r_ksqb_userscore_mark")
        private String ksqbUserScoreMark;

        /**
         * 快手授信模式
         */
        private String creditMode;

        /**
         * 快手借款模式
         * NORMAL	普通模式。授信成功之后才能发起借款
         * RESERVATION	预约模式。在发起授信后，可以发起预约借款
         */
        private String ksLoanMode;

    }


}

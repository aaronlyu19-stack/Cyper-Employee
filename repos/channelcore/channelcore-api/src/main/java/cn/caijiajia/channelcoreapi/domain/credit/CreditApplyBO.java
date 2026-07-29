package cn.caijiajia.channelcoreapi.domain.credit;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyBusinessType;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.credit.RealNameStatus;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SimplePropertyPreFilter;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * <pre>
 * 进件申请业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CreditApplyBO extends BaseBO {

    /**
     * 渠道
     */
    @NotEmpty(message = "渠道不能为空")
    private String channel;
    /**
     * 渠道用户id
     */
    @NotEmpty(message = "渠道用户id不能为空")
    private String cuid;
    /**
     * 内部用户id
     */
    private String uid;
    /**
     * 渠道授信流水号
     */
    @NotEmpty(message = "渠道授信流水号不能为空")
    private String applySerial;
    /**
     * 内部授信id
     */
    private String lawId;
    /**
     * 用户基本信息
     */
    @Valid
    @NotNull(message = "用户基本信息不能为空")
    private UserBaseInfo userBaseInfo;
    /**
     * 身份证信息
     */
    private IdentificationInfo identificationInfo;
    /**
     * 人脸信息
     */
    private FaceInfo faceInfo;
    /**
     * 联系人信息
     */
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
    private CreditApplyExtendFacts creditApplyExtendFacts;
    /**
     * 重转轻标识
     */
    private Indicator diversionFlag;
    /**
     * 授信申请状态
     */
    private CreditApplyStatus creditApplyStatus;
    /**
     * 进件提交结果
     */
    private Indicator creditApplySubmitResult;
    /**
     * 进件提交信息
     */
    private String creditApplySubmitMsg;

    /**
     * 提审授信信息
     */
    private String creditType;
    
    /**
     * tradengine 审核类型
     * 
     * 融担业务需要传“RISK_AND_SAVE”
     */
    private String auditType;
    
    /**
     * 风险审核业务类型
     */
    private CreditApplyBusinessType creditApplyBusinessType;
    
    /**
     * 资信推送成功标识
     */
    private Indicator pushCreditDataSuccess;
    
    /**
     * 渠道需要ocr标记
     */
    private Indicator channelOcrFlag;
    
    /**
     * 身份证OCR解析成功标识
     */
    private Indicator idNoOcrParseSuccess;
    
    /**
     * 身份证OCR解析执行次数
     */
    private Integer idNoOcrParseRunNum = 0;
    
    /**
     * 授信提交日期
     * yyyy-MM-dd HH:mm:ss
     * 文件网关需要
     */
    private LocalDateTime creditSubmitTime;

    /**
     * 授信申请金额
     */
    private Integer amount;

    /**
     * 单笔单批直接授信成功标识
     */
    private Indicator singleBatchCreditDirectSuccess;

    /**
     * 通知结果状态
     */
    private String creditNotifyStatus;

    /**
     * 通知结果信息
     */
    private String creditNotifyMsg;

    /**
     * 实名状态
     */
    private RealNameStatus realNameStatus;

    /**
     * 渠道授信ID
     */
    private String channelAccountId;

    /**
     * 转换为json字符串，同时排除指定字段，如：Base64字段，避免字段过长
     *
     * @return json字符串
     */
    public String toJsonStringByFilter() {
        SimplePropertyPreFilter filter = new SimplePropertyPreFilter();
        filter.getExcludes().add("facePhotoBase64");
        filter.getExcludes().add("idCardFrontBase64");
        filter.getExcludes().add("idCardBackBase64");
        return JSON.toJSONString(this, filter);
    }

    /**
     * 是否进行进件撞库
     **/
    private Indicator creditAccess;

}

package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.*;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <pre>
 * 授信请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqCreditApplyRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 3538971905120174681L;

    /**
     * 合作方用户ID
     */
    @NotBlank(message = "合作方用户ID不能为空")
    private String userId;
    /**
     * 授信申请流水号
     */
    @NotBlank(message = "授信申请流水号不能为空")
    private String applyNo;
    /**
     * 用户基本信息
     */
    @Valid
    @NotNull(message = "用户基本信息不能为空")
    private TcfqUserBaseInfo userBaseInfo;
    /**
     * 身份证信息
     */
    @Valid
    @NotNull(message = "身份证信息不能为空")
    private TcfqIdentificationInfo identificationInfo;
    /**
     * 人脸活体信息
     */
    @Valid
    @NotNull(message = "人脸活体信息不能为空")
    private TcfqFaceInfo faceInfo;
    /**
     * 联系人信息
     */
    @Valid
    @NotNull(message = "联系人信息不能为空")
    private TcfqContactInfo contactInfo;
    /**
     * 定位信息
     */
    @Valid
    @NotNull(message = "定位信息不能为空")
    private TcfqLocationInfo locationInfo;
    /**
     * 银行卡信息
     */
    private TcfqCardInfo cardInfo;
    /**
     * 设备信息
     */
    @Valid
    private TcfqDeviceInfo deviceInfo;
    /**
     * 商户信息
     */
    private TcfqMerchantInfo merchantInfo;
    /**
     * 埋点信息
     */
    @Valid
    private TcfqTrackingInfo trackingInfo;
    /**
     * 其他扩展信息
     */
    private TcfqExtendInfo extendInfo;
    /**
     * 交互信息
     */
    @Valid
    private TcfqMutualInfo mutualInfo;

}

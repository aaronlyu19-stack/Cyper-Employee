package cn.caijiajia.channelcore.difference.aqy.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.aqy.entity.webvo.*;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 授信请求
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyCreditApplyRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 8024879806927882052L;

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
    private AqyUserBaseInfo userBaseInfo;

    /**
     * 身份证信息
     */
    @Valid
    @NotNull(message = "身份证信息不能为空")
    private AqyIdentificationInfo identificationInfo;

    /**
     * 人脸活体信息
     */
    @Valid
    @NotNull(message = "人脸活体信息不能为空")
    private AqyFaceInfo faceInfo;
    /**
     * 联系人信息
     */
    @Valid
    @NotNull(message = "联系人信息不能为空")
    private AqyContactInfo contactInfo;

    /**
     * 定位信息
     */
    @Valid
    @NotNull(message = "定位信息不能为空")
    private AqyLocationInfo locationInfo;

    /**
     * 银行卡信息
     */
    private AqyCardInfo cardInfo;

    /**
     * 设备信息
     */
    @Valid
    @NotNull(message = "设备信息不能为空")
    private AqyDeviceInfo deviceInfo;

}

package cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.skzx.entity.vo.*;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <pre>
 * 360数科智信授信请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkzxCreditApplyRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 3140288562665438852L;
    /**
     * 用户
     */
    @NotBlank(message = "用户不能为空")
    private String userId;
    /**
     * 申请单号
     */
    @NotBlank(message = "申请单号不能为空")
    private String creditApplyNo;
    /**
     * 申请时间
     * yyyyMMddHHmmss
     */
    @NotBlank(message = "申请时间不能为空")
    private String applyTime;
    /**
     * 申请产品
     * 用于区分合作方内部产品线
     */
    @NotBlank(message = "申请产品不能为空")
    private String productCode;
    /**
     * 用户信息
     */
    @Valid
    @NotNull(message = "申请产品不能为空")
    private SkzxUserInfo userInfo;
    /**
     * 身份证OCR
     */
    @Valid
    private SkzxIdCardOcrInfo idCardOcrInfo;
    /**
     * 人脸识别
     */
    @Valid
    private SkzxFaceInfo faceInfo;
    /**
     * 联系人
     */
    @Valid
    private SkzxLinkmanInfo linkmanInfo;
    /**
     * 银行卡信息
     */
    @Valid
    private SkzxBankCardInfo bankCardInfo;
    /**
     * 地理位置信息
     */
    private SkzxGeoInfo geoInfo;
    /**
     * 借款相关协议签署时间
     * yyyyMMddHHmmss
     */
    @NotBlank(message = "借款相关协议签署时间不能为空")
    private String agreementTime;

    /**
     * 流程类型
     * FASTLOAN 预借款流程
     * NORMAL 普通流程
     * 未传时，默认 NORMAL
     */
    private String flowType;
}

package cn.caijiajia.channelcoreapi.api.controller.zhx.bean;

import cn.caijiajia.channelcoreapi.domain.credit.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * <pre>
 * 担保授信申请业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ZhxCreditApplyVo {

    /**
     * 用户基本信息
     */
    @Valid
    @NotNull(message = "用户基本信息不能为空")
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



}

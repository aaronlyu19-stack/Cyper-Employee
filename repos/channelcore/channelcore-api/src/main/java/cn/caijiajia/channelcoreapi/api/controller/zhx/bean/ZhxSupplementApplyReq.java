package cn.caijiajia.channelcoreapi.api.controller.zhx.bean;

import cn.caijiajia.channelcore.enums.SupplementSceneEnum;
import cn.caijiajia.channelcoreapi.api.controller.BaseReq;
import cn.caijiajia.channelcoreapi.domain.credit.IdentificationInfo;
import cn.caijiajia.channelcoreapi.domain.credit.LbsInfo;
import cn.caijiajia.channelcoreapi.domain.credit.UserBaseInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 担保提审请求参数
 *
 * @author liuchenglong
 * @date 2025-02-14 16:34
 */
@Getter
@Setter
@Accessors(chain = true)
public class ZhxSupplementApplyReq extends BaseReq {

    private static final long serialVersionUID = -3335141465732190705L;

    @ApiModelProperty("入口场景")
    @NotNull(message = "入口场景不能为空")
    private SupplementSceneEnum supplementSceneEnum;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 用户基本信息
     */
    private UserBaseInfo userBaseInfo;

    /**
     * 身份证信息
     */
    @Valid
    private IdentificationInfo identificationInfo;

    /**
     * 定位信息
     */
    private LbsInfo lbsInfo;

}

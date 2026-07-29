package cn.caijiajia.channelcoreapi.domain.credit;


import cn.caijiajia.channelcore.enums.SupplementSceneEnum;
import cn.caijiajia.channelcoreapi.api.controller.zhx.bean.ZhxCreditApplyVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author xiayu
 */
@Getter
@Setter
@ApiModel("客户补件业务对象")
public class CreditSupplementInfoBo {


    @ApiModelProperty("入口场景")
    @NotNull(message = "入口场景不能为空")
    private SupplementSceneEnum supplementSceneEnum;

    /**
     * 业务流水号
     */
    private String bizSerial;

    private String cuid;

    private String uid;

    private String channel;

    /**
     * 用户基本信息
     */
    private UserBaseInfo userBaseInfo;

    /**
     * 身份证信息
     */
    private IdentificationInfo identificationInfo;


    /**
     * 定位信息
     */
    private LbsInfo lbsInfo;
}



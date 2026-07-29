package cn.caijiajia.payment.common.resp;

import cn.caijiajia.payment.common.enums.CbsModifyTypeEnum;
import cn.caijiajia.payment.common.enums.CbsStatusEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * CBS联行号信息VO
 * 用于API响应
 *
 * @author CBS System
 * @date 2026-02-03
 */
@Getter
@Setter
public class CbsCnapsInfoVO {

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "银行行别代码")
    private String bankCode;

    @ApiModelProperty(value = "6位城市码")
    private String cityCode;

    @ApiModelProperty(value = "联行号")
    private String cnapsCode;

    @ApiModelProperty(value = "联行号类别")
    private String type;

    @ApiModelProperty(value = "结束日期")
    private Date expiredDate;

    @ApiModelProperty(value = "网点全名")
    private String fullName;

    @ApiModelProperty(value = "联行号更新时间")
    private Date modifyDate;

    @ApiModelProperty(value = "变更类别：I-新增/U-更新/D-作废")
    private CbsModifyTypeEnum modifyType;

    @ApiModelProperty(value = "关联联行号")
    private String relateCode;

    @ApiModelProperty(value = "行号状态：A-正常，其他异常")
    private CbsStatusEnum status;

    @ApiModelProperty(value = "有效日期")
    private Date validDate;

    @ApiModelProperty(value = "银行类型名称")
    private String bankTypeName;

    @ApiModelProperty(value = "省份代码")
    private String provinceCode;

    @ApiModelProperty(value = "城市名称")
    private String cityName;

    @ApiModelProperty(value = "省份名称")
    private String provinceName;

    @ApiModelProperty(value = "数据来源渠道类型")
    private String channelType;
}

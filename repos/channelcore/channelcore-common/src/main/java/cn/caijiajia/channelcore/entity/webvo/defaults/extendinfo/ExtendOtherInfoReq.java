package cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;

/**
 * 渠道其他扩展信息
 *
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("渠道其他扩展信息")
public class ExtendOtherInfoReq implements Serializable {

    private static final long serialVersionUID = -3596174793455722026L;
    /**
     * 营业员关联用户个数
     * 当前用户申请时,对应营业员id在近7日/近3日/当日/近3小时/近1小时关联申请用户数个数
     */
    @JSONField(name = "other_relevance_sales_man_num")
    @ApiModelProperty("营业员关联用户个数")
    private Integer relevancesalesManNum;
    /**
     * 商户关联用户个数
     * 当前用户申请时，对应商户id在近7日/近3日/当日/近3小时/近1小时关联申请用户数个数
     */
    @JSONField(name = "other_relevance_mer_id_num")
    @ApiModelProperty("商户关联用户个数")
    private Integer relevanceMerIdNum;
    /**
     * 申请人lbs是否与商户lbs一致
     */
    @JSONField(name = "other_lbs_is_accord")
    @ApiModelProperty("申请人lbs是否与商户lbs一致")
    private String lbsIsAccord;
    /**
     * 是否内部负面名单客户
     */
    @JSONField(name = "other_is_negative")
    @ApiModelProperty("是否内部负面名单客户")
    private String isNegative;
    /**
     * 客户历史申请次数
     */
    @JSONField(name = "other_history_apply_num")
    @ApiModelProperty("客户历史申请次数")
    private Integer historyApplyNum;

}

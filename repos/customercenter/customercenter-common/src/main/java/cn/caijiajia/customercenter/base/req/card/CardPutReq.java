package cn.caijiajia.customercenter.base.req.card;

import cn.caijiajia.customercenter.base.enums.CardChangeTypeEnum;
import cn.caijiajia.customercenter.base.enums.CardTypeEnum;
import cn.caijiajia.customercenter.base.req.BaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 卡修改/绑定请求参数
 *
 * @author 黄昊
 * @date 2024/4/29 4:08 PM
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardPutReq extends BaseReq {

    /**
     * 卡号id 数据迁移过程中使用，当所有流量迁移到新客户中心，该字段废弃
     */
    @ApiModelProperty("卡号id")
    private String cardId;

    /**
     * 卡号
     */
    @ApiModelProperty("卡号")
    private String cardNo;

    /**
     * 卡类型
     */
    @ApiModelProperty("卡类型")
    private CardTypeEnum cardType;

    /**
     * 证件号
     */
    @ApiModelProperty("证件号")
    private String certificateNo;

    /**
     * 证件类型 身份证：1
     */
    @ApiModelProperty("证件类型")
    private Integer certificateType;

    /**
     * 用户姓名
     */
    @ApiModelProperty("用户姓名")
    private String name;


    /**
     * 请求数据来源（rc/re）
     */
    @ApiModelProperty("请求数据来源（rc/re）")
    private String dataSource;

    /**
     * 卡绑定手机号
     */
    @ApiModelProperty("卡绑定手机号")
    private String mobile;

    /**
     * 信用卡额度
     */
    @ApiModelProperty("信用卡额度")
    private Integer creditLimit;

    /**
     * 需要操作的绑定渠道，如果穿的变更类型是解绑，那么则是解绑该渠道
     */
    @ApiModelProperty("绑定渠道")
    private String bindChannel;

    /**
     * 卡操作变更类型 (绑定/解绑等)
     */
    @ApiModelProperty("卡操作变更类型")
    @NotNull(message = "卡操作变更类型不能为空")
    private CardChangeTypeEnum operationType;

    /**
     * 信用卡还款日期
     */
    @ApiModelProperty("信用卡还款日期")
    private String repaymentDay;

    /**
     * 卡创建日期(REQ-30782 用于落表上游虚拟uid首次绑卡成功时间)
     */
    @ApiModelProperty("卡创建日期")
    private Date createdAt;

}

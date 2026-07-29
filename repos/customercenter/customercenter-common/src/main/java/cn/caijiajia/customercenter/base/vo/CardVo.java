package cn.caijiajia.customercenter.base.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 查询card信息返回
 *
 * @author 黄昊
 * @date 2024/4/29 6:39 PM
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CardVo extends CardBinVo {


    /**
     * 卡id
     */
    @ApiModelProperty("卡id")
    private String cardId;

    /**
     * 卡号
     */
    @ApiModelProperty("卡号")
    private String cardNo;

    /**
     * 客户号
     */
    @ApiModelProperty("客户号")
    private String customerNo;

    /**
     * 信用卡限额
     */
    @ApiModelProperty("信用卡限额")
    private Integer creditCardLimit;

    /**
     * 信用卡还款日
     */
    @ApiModelProperty("信用卡还款日")
    private String creditCardDueDate;

    /**
     * 绑定渠道
     */
    @ApiModelProperty("绑定渠道")
    private List<String> bindChannels;

    /**
     * 手机号
     */
    @ApiModelProperty("手机号")
    private String mobile;

    /**
     * uid
     */
    @ApiModelProperty("uid")
    private String uid;

    /**
     * 用户姓名
     */
    @ApiModelProperty("用户姓名")
    private String name;

    /**
     * 证件类型(非实名用户该字段为空)
     */
    @ApiModelProperty("证件类型")
    private Integer certificateType;

    /**
     * 证件号
     */
    @ApiModelProperty("证件号")
    private String certificateNo;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private Date createdAt;

    /**
     * 修改时间
     */
    @ApiModelProperty("修改时间")
    private Date updatedAt;

    /**
     * 数据来源
     */
    @ApiModelProperty("数据来源")
    private String dataSource;

}

package cn.caijiajia.customeroperation.common.resp;

import cn.caijiajia.customercenter.base.enums.CardTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 客户银行卡脱敏信息
 *
 * @author 付晓飞
 * @date 2025/3/21 11:11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardMaskDto {

    /**
     * 卡id
     */
    @ApiModelProperty("卡id")
    private String cardId;

    /**
     * 卡号（脱敏）
     */
    @ApiModelProperty("卡号（脱敏）")
    private String cardNo;

    /**
     * 卡账户类型（1类户，2类户）
     */
    private String accountType;

    /**
     * 发卡行识别码
     */
    @ApiModelProperty("发卡行识别码")
    private String cardBin;


    /**
     * 卡类型 CREDIT， DEBI
     * @see CardTypeEnum
     */
    @ApiModelProperty("卡类型 CREDIT， DEBI")
    private String cardType;

    /**
     * 银行名称
     */
    @ApiModelProperty("银行名称")
    private String bankName;

    /**
     * 银行英文简称
     */
    @ApiModelProperty("银行英文简称")
    private String baofuBankCode;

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


}

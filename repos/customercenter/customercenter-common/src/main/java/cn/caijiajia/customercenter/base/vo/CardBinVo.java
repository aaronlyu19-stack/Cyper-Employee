package cn.caijiajia.customercenter.base.vo;

import cn.caijiajia.customercenter.base.enums.CardTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 查询cardbin信息返回vo
 *
 * @author 黄昊
 * @date 2024/4/29 3:02 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardBinVo {

    /**
     * 发卡行识别码
     */
    @ApiModelProperty("发卡行识别码")
    private String cardBin;

    /**
     * 卡号长度
     */
    @ApiModelProperty("卡号长度")
    private Integer length;

    /**
     * 卡名(eg.中银JCB卡金卡)
     */
    @ApiModelProperty("卡名(eg.中银JCB卡金卡)")
    private String cardName;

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
     * 银联银行代码
     */
    @ApiModelProperty("银联银行代码")
    private String unipayBankCode;

    /**
     * 银行英文简称
     */
    @ApiModelProperty("银行英文简称")
    private String baofuBankCode;

    /**
     * 总行英文简称
     */
    @ApiModelProperty("总行英文简称")
    private String supernetBankCode;

    /**
     * 总行行号
     */
    @ApiModelProperty("总行行号")
    private String supernetBankNo;

}

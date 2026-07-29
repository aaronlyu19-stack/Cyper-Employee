package cn.caijiajia.customercenter.base.msg;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 接收cardbin消息信息
 *
 * @author 黄昊
 * @date 2024/5/6 3:17 PM
 */
@Data
public class CardBinMsg {
    /**
     * 卡名称
     */
    private String cardName;
    /**
     * 卡bin
     */
    @NotBlank
    private String cardBin;
    /**
     * 卡类型
     */
    @NotBlank
    private String cardType;
    /**
     * 支持卡长度
     */
    @NotNull
    private Integer cardNoLength;
    /**
     * 发卡行行号
     */
    private String bankCode;
    /**
     * 发卡行名称
     * 如：中国农业银行
     */
    @NotBlank
    private String bankName;
    /**
     * 发卡行简称
     * 如：农业银行
     */
    private String bankShortName;
    /**
     * 银行缩写编码
     * 如：CBC
     */
    private String bankAbbr;
}

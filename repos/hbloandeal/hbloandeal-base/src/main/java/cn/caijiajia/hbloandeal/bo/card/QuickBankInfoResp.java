package cn.caijiajia.hbloandeal.bo.card;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 一键绑卡支持的银行卡列表返回
 *
 * @author sjh
 * @date 2022/1/19 5:01 PM
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuickBankInfoResp {
    @ApiModelProperty("支持的银行卡列表")
    public List<QuickBankInfoList> quickBankInfoList;

    @ApiModelProperty("灰度控制")
    private boolean quickBindGray;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QuickBankInfoList {
        @ApiModelProperty("银行名称")
        private String bankName;

        @ApiModelProperty("绑卡类型")
        private String cardType;

        @ApiModelProperty("银行卡编码")
        private String bankCode;

        @ApiModelProperty("图标信息")
        private String iconUrl;

        @ApiModelProperty("银行名称和code")
        private String bankNmCode;

        @ApiModelProperty("优先级")
        private Integer bankOrder;
    }
}

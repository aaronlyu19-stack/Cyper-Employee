package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @description: 查询默认卡请求
 * @author: wuqingwu
 * @create: 2022/08/15 13:45
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefaultDebitCardReq {

    @ApiModelProperty("uid")
    @NotBlank(message = "uid不能为空")
    private String uid;

    @ApiModelProperty("所属渠道")
    private Function cardChannel;

    @ApiModelProperty("业务类型list")
    private List<BusinessTypeEnum> busiTypeList;

    @ApiModelProperty("银行信息列表")
    private List<AssetBankComponent> assetBankList;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssetBankComponent {

        @ApiModelProperty("资方")
        private BankEnum assetBank;

        @ApiModelProperty("资金包")
        private String assetId;
    }
}


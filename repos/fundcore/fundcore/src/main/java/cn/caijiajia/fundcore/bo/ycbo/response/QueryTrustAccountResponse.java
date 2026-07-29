package cn.caijiajia.fundcore.bo.ycbo.response;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "信托余额查询响应报文")
public class QueryTrustAccountResponse {

    @ApiModelProperty(value = "结果数据")
    @JSONField(name = "Data")
    private QueryTrustAccountData data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "信托余额信息")
    public static class QueryTrustAccountData {

        //资金方
        @ApiModelProperty(value = "资金方")
        @JSONField(name = "Bank")
        private String bank;

        //产品编号
        @JSONField(name = "ProductCode")
        @ApiModelProperty(value = "产品编号")
        private String productCode;

        //信托专户账号
        @JSONField(name = "AccountNo")
        @ApiModelProperty(value = "信托专户账号")
        private String accountNo;

        //信托专户名
        @JSONField(name = "AccountName")
        @ApiModelProperty(value = "信托专户名")
        private String accountName;

        //信托产品合同号
        @JSONField(name = "ContractNo")
        @ApiModelProperty(value = "信托产品合同号")
        private String contractNo;

        //信托专户开户行
        @JSONField(name = "AccountBankName")
        @ApiModelProperty(value = "信托专户开户行")
        private String accountBankName;

        //信托专户余额
        @JSONField(name = "Balance")
        @ApiModelProperty(value = "信托专户余额")
        private BigDecimal balance;

        // 未结算余额
        @JSONField(name = "UnSetteledAmount")
        @ApiModelProperty(value = "未结算余额")
        private BigDecimal unSetteledAmount;

        //查询时间
        @JSONField(name = "QueryDateTime")
        @ApiModelProperty(value = "查询时间")
        private Date queryDateTime;
    }
}


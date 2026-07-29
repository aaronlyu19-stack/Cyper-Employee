package cn.caijiajia.payment.common.resp.paymgr.account;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 查询银行账号信息
 */
@Data
@ApiModel(value = "查询银行账号信息")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryAccountBankCardInfoResp {

    private String bankCardNoId;

    private String bankCardNo;

    private String bankCode;

    private String bankName;

}

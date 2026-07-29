package cn.caijiajia.accountingoperation.common.resp.offlinerepay;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Date:2019/1/9
 * Time:下午4:11
 *
 * @author:lilongsheng
 */
@ApiModel("不允许部分还款的资金方响应")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NeedRepayBankListResp {
    List<String> needRepayBankList;
}

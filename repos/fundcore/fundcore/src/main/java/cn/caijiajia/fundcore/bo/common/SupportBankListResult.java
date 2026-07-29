package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 京东金条支持银行列表查询响应
 *
 * @Auhtor wuhongwei
 * @Date 2021/11/5
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupportBankListResult implements IBaseResult{
    /**
     * 状态
     */
    private StatusEnum status;

    /**
     * 状态码
     */
    private String retCode;

    /**
     * 描述信息
     */
    private String retMsg;

    /**
     * 支持银行列表
     */
    private List<QuerySupportBankResp.SupportBank> supportBankList;

}

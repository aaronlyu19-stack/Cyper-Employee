package cn.caijiajia.payment.common.resp.paymgr.account;

import cn.caijiajia.payment.common.resp.paging.BasePagingResultResp;
import io.swagger.annotations.ApiModel;
import lombok.*;

import java.util.List;

/**
 * 账户列表查询响应
 *
 * @author: wuqingwu
 * @create: 2025/04/29 15:26
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "账户列表查询响应")
public class QueryAccountListResp extends BasePagingResultResp {

    private List<AccountVo> accountVoList;
}

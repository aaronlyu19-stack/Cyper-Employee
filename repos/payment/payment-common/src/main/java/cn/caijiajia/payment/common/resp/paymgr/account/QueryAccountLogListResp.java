package cn.caijiajia.payment.common.resp.paymgr.account;

import cn.caijiajia.payment.common.resp.paging.BasePagingResultResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 账户日志列表查询
 *
 * @author: wuqingwu
 * @create: 2025/08/21 18:34
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "账户日志列表查询")
public class QueryAccountLogListResp  extends BasePagingResultResp {

    @ApiModelProperty(value = "账户日志列表")
    private List<AccountLogVo> accountLogVoList;
}

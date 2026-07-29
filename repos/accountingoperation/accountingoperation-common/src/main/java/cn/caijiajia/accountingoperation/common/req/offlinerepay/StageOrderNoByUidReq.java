package cn.caijiajia.accountingoperation.common.req.offlinerepay;

import cn.caijiajia.accountingoperation.common.dto.AccountDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2019/1/9
 * Time:下午4:05
 *
 * @author:lilongsheng
 */
@ApiModel("获取分期计划详情请求")
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class StageOrderNoByUidReq {
    @ApiModelProperty("账户信息")
    AccountDto accountDto;
}

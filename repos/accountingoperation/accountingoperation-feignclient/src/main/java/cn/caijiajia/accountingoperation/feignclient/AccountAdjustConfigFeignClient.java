package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseAdjustReasonGroupBo;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveReasonGroupGetReq;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.validation.Valid;
import java.util.List;

/**
 * 调账配置
 * @author maxinyu
 * @description:
 * @date 2023-10-23 11:12
 */
@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface AccountAdjustConfigFeignClient {

    @ApiOperation("查询调账分组")
    @RequestMapping(value = "/reserveConfig/queryAdjustGroup", method = RequestMethod.POST)
    List<RepayReverseAdjustReasonGroupBo> queryAdjustGroup(@RequestBody @Valid ReserveReasonGroupGetReq groupReq);

}

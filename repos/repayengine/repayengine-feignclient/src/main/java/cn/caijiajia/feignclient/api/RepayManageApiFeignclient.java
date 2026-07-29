package cn.caijiajia.feignclient.api;

import cn.caijiajia.repayengine.common.api.constant.ServiceConstant;
import cn.caijiajia.repayengine.common.api.req.RepayRecordReq;
import cn.caijiajia.repayengine.common.api.resp.RepayRecordResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;


/**
 * 还款管理接口
 *
 * @description: 还款管理接口
 * @author: yude
 * @create: 2025-07-05 09:05
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface RepayManageApiFeignclient {

    /**
     * 分页查询还款记录
     *
     * @param req 请求对象
     * @return 还款记录
     */
    @ApiOperation("获取还款申请记录")
    @PostMapping("/repay/queryRepayRecord")
    public RepayRecordResp queryRepayRecord(@Valid @RequestBody RepayRecordReq req);
}




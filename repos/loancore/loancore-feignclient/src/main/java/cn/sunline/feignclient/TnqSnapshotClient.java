package cn.sunline.feignclient;

import cn.sunline.feignclient.model.tnq.TnqLoanSnapshotReqFeign;
import cn.sunline.feignclient.model.tnq.TnqLoanSnapshotRespFeign;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * <pre>
 * 快照数据查询接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/9
 */
@FeignClient(name = "loancore")
public interface TnqSnapshotClient {

    /**
     * 订单快照数据查询接口
     * @param req
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/loancore/tnqLoanSnapshot", method = RequestMethod.POST)
    TnqLoanSnapshotRespFeign tnqLoanSnapshot(@RequestBody TnqLoanSnapshotReqFeign req);
}

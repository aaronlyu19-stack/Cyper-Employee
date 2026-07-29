package cn.caijiajia.lendengine.feignclient;

import cn.caijiajia.lendengine.common.preloan.PreLendExecutionReq;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * Created by zengxiaojie on 2019/08/07.
 */
@FeignClient(value = "lendengine", path = "/lendengine")
public interface LendEnginePreLoanFeignClient {


    @RequestMapping(value = "/lendV3/hasPreLoan/{uid}", method = RequestMethod.GET)
    Boolean hasPreLoanInfo(@PathVariable("uid") String uid);


    @PostMapping("/lendV3/execution/preLoan")
    void preLoanExecution(PreLendExecutionReq preLendExecutionReq);

    @RequestMapping(value = "/lendV3/preLoan/{uid}", method = RequestMethod.DELETE)
    String preLoanDataClear(@PathVariable("uid") String uid);

    /**
     * 检查用户是否有进行中的预借款数据，状态为INIT或PROCESSING
     *
     * @param uid 用户唯一标识符
     * @return 如果用户有待处理的预借款请求或最近一次借款申请未完成，返回true；否则返回false
     */
    @RequestMapping(value = "/lendV3/hasPreLoanRecordsInProcess/{uid}", method = RequestMethod.GET)
    Boolean hasPreLoanRecordsInProcess(@PathVariable("uid") String uid);
}

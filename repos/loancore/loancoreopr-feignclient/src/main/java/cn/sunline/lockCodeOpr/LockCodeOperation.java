package cn.sunline.lockCodeOpr;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.feignReq.LockCodeReq;
import cn.sunline.feignReq.LockCodeResultResp;

@FeignClient(name="loancoreopr")
public interface LockCodeOperation {

    /**
     *<p>
     *     查询CLS_LOAN(借据信息表)表列表
     *</p>
     * @param request
     * @return
     * @throws Exception
     */
    @RequestMapping(value = "/loancoreopr/lockCodeOperation/list" , method = RequestMethod.POST)
    FetchResponse queryLockCodeOperationList(LockCodeReq request) throws Exception;
    
    
    /**
     * 
     * 查询所有锁定码
     */
    @RequestMapping(value = "/loancoreopr/lockCodeParamData" , method = RequestMethod.GET)
    FetchResponse lockCodeParamData() throws Exception;
    
    /**
     * 
     * 查询分期信息
     */
    @RequestMapping(value = "/loancoreopr/termQuery" , method = RequestMethod.POST)
    LockCodeResultResp queryTermInfo(LockCodeReq req) throws Exception;
    
    /**
     * 
     * 停息挺费
     */
    @RequestMapping(value = "/loancoreopr/updateTermDealType" , method = RequestMethod.POST)
    LockCodeResultResp updateTermDealType(LockCodeReq req) throws Exception;
    
    /**
     * 
     * 操作借据，合同锁定码
     */
    @RequestMapping(value = "/loancoreopr/commitEditOperation" , method = RequestMethod.POST)
    LockCodeResultResp editLockCodeGroup(LockCodeReq req) throws Exception;
}

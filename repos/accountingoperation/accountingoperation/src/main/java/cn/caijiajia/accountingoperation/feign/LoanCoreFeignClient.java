package cn.caijiajia.accountingoperation.feign;

import cn.caijiajia.accountingoperation.common.req.loancore.TFCWithdrawVoidReq;
import cn.caijiajia.accountingoperation.common.req.loancore.TNMAssetTaggingReq;
import cn.caijiajia.accountingoperation.common.resp.loancore.TFCWithdrawVoidResp;
import cn.caijiajia.accountingoperation.common.resp.loancore.TNMAssetTaggingResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author xiongzixuan
 * @date 2020/5/14 2:48 PM
 */
@FeignClient(name = "loancore", path = "/loancore")
public interface LoanCoreFeignClient {

    /**
     * 批量打标
     * @param tnmAssetTaggingReq
     * @return
     */
    @PostMapping(value = "/tnmAssetTagging")
    TNMAssetTaggingResp assetTagging(@RequestBody TNMAssetTaggingReq tnmAssetTaggingReq);

    /**
     * 批量退汇
     * @param tfcWithdrawVoidReq
     * @return
     */
    @PostMapping(value = "/tfcWithdrawVoid")
    TFCWithdrawVoidResp tfcWithdrawVoid(@RequestBody TFCWithdrawVoidReq tfcWithdrawVoidReq);

}

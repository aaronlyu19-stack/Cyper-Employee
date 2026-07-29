package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.raisecredit.common.bo.LiftLimitBo;
import cn.caijiajia.raisecredit.common.bo.QuestionListBo;
import cn.caijiajia.raisecredit.common.bo.creditapply.CreditApplyInfoBo;
import cn.caijiajia.raisecredit.common.constant.ApplyTypeEnum;
import cn.caijiajia.raisecredit.common.req.credit.GetCreditApplyInfoReq;
import cn.caijiajia.raisecredit.common.resp.AuditStatusResp;
import cn.caijiajia.raisecredit.common.resp.LightAuditDetailResp;
import cn.caijiajia.raisecredit.common.resp.RecommendChannelResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * LoanStageOrderFeignClient
 *
 * @author: huang_jiangling
 * @date: 2019-08-22
 **/
@FeignClient(name = "raisecredit", path = "/raisecredit")
public interface RaisecreditFeignClient {


    @PostMapping("creditApply/applyInfo")
    List<CreditApplyInfoBo> queryApplyInfoList(@RequestBody GetCreditApplyInfoReq req);

    @GetMapping("/checkLiftLimit/{uid}")
    LiftLimitBo checkLiftLimit(@PathVariable("uid") String uid);


    @GetMapping("/getRecommendChannels")
    RecommendChannelResp getRecommendChannels(@RequestParam("uid") String uid, @RequestParam("sessionId") String sessionId, @RequestParam("applyType") ApplyTypeEnum applyType);


    @GetMapping("/getUserCreditLimit/{uid}")
    LightAuditDetailResp getUserCreditLimit(@PathVariable("uid") String uid);

    /**
     * 根据uid查询用户审核状态
     *
     * @param uid
     * @return
     */
    @GetMapping("/getAuditStatus")
    AuditStatusResp selectAuditStatus(@RequestParam("uid") String uid);


    @GetMapping("/getQuestions")
    QuestionListBo getQuestions(@RequestParam("uid") String uid);

}

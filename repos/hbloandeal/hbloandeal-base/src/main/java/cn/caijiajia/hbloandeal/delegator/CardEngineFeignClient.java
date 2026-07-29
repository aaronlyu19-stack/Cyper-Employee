package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.cardengine.common.req.*;
import cn.caijiajia.cardengine.common.req.defaultcard.DefaultDebitCardQueryReq;
import cn.caijiajia.cardengine.common.resp.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.Map;

@FeignClient(name = "cardengine", path = "/cardengine")
public interface CardEngineFeignClient {


    /**
     * 尝试进行协议支付绑卡操作，需要时会发送动码
     *
     * @param req
     * @return
     */
    @PostMapping("/card/debit/pre_bind")
    PreBindDebitCardResp preBindDebitCard(@Valid @RequestBody PreBindDebitCardReq req);

    /**
     * 动码校验，完成协议支付绑卡
     *
     * @param req
     * @return
     */
    @PostMapping("/card/debit/resume_bind")
    ResumeBindDebitCardResp resumeBindDebitCard(@Valid @RequestBody ResumeBindDebitCardReq req);

    /**
     * 获取用户资方默认还款卡
     *
     * @param req
     * @return
     */
    @PostMapping("/card/debit/fetch_default_card_list")
    DefaultDebitCardListResp fetchDefaultDebitCardList(@Valid @RequestBody DefaultDebitCardListReq req);

    /**
     * 根据条件获取默认还款卡
     *
     * @param req
     * @return
     */
    @GetMapping("/card/debit/default_card")
    DefaultDebitCardResp fetchDefaultDebitCard(@SpringQueryMap DefaultDebitCardQueryReq req);

    /**
     * 签约状态查询
     *
     * @param req
     * @return
     */
    @GetMapping("/card/debit/sign_status")
    boolean signStatus(@SpringQueryMap SignStatusReq req);
}

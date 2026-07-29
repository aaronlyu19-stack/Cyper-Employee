package cn.caijiajia.channelcore.apiController;

import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditApplyReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditApplyResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditResultReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditResultResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.*;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepaySubmitReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepaySubmitResp;
import org.springframework.web.bind.annotation.*;

/**
 * <strong>API发布控制器</strong>
 *
 * @author shaowei.duan
 */
@RestController
@RequestMapping(value = "/innerReceiveMessage")
public class ApiPushlishControllect {
    /**
     * 授信申请
     *
     * @param creditApplyReq
     * @return
     */
    @PostMapping(value = "/creditApply")
    @ResponseBody
    public CreditApplyResp creditApply(@RequestBody CreditApplyReq creditApplyReq) {
        return null;
    }

    /**
     * 授信结果查询
     *
     * @param creditResultReq
     * @return
     */
    @PostMapping(value = "/creditResult")
    @ResponseBody
    public CreditResultResp creditResult(@RequestBody CreditResultReq creditResultReq) {
        return null;
    }

    /**
     * 贷中审核提交
     *
     * @param lendSubmitReq
     * @return
     */
    @PostMapping(value = "/lendGuaranteeReview")
    @ResponseBody
    public LendSubmitResp lendGuaranteeReview(@RequestBody LendSubmitReq lendSubmitReq) {
        return null;
    }

    /**
     * 贷中审核结果查询
     *
     * @param lendResultQueryReq
     * @return
     */
    @PostMapping(value = "/lendGuaranteeResultQuery")
    @ResponseBody
    public LendResultQueryResp lendGuaranteeResultQuery(@RequestBody LendResultQueryReq lendResultQueryReq) {
        return null;
    }

    /**
     * 渠道放款状态通知
     *
     * @param lendGuaranteeLoanNotifyReq
     * @return
     */
    @PostMapping(value = "/guaranteeLoanNotify")
    @ResponseBody
    public LendResultQueryResp guaranteeLoanNotify(@RequestBody LendGuaranteeLoanNotifyReq lendGuaranteeLoanNotifyReq) {
        return null;
    }

    /**
     * 还款提交
     *
     * @param repaySubmitReq
     * @return
     */
    @PostMapping(value = "/repaySubmit")
    @ResponseBody
    public RepaySubmitResp repaySubmit(@RequestBody RepaySubmitReq repaySubmitReq) {
        return null;
    }
}

package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.hbloandeal.common.bo.RebuildLendRecordResponse;
import cn.caijiajia.hbloandeal.service.TransLogOrderFailedService;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.translog.req.TransLogForm;
import cn.caijiajia.hbloandeal.translog.resp.RefundDetailVO;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.tradeorder.common.constant.trade.TradeBizType;
import cn.caijiajia.tradeorder.common.req.view.TradeDataReq;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * TransLogController - 交易流水
 *
 * @author: huang_jiangling
 * @date: 2019-07-16
 **/
@RestController
@RequestMapping("/transLog")
public class TransLogController {

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private TransLogOrderFailedService transLogOrderFailedService;

    @InitBinder("tradeDataReq")
    public void initBinder(WebDataBinder binder) {
        binder.addValidators(new TradaDataReqValidator());
    }


    //---------------------------------------------------------------------
    // 以下是-控制器；
    //---------------------------------------------------------------------

    /**
     * 获取交易流水；
     */
    @RequestMapping(value = "/transLogList", method = RequestMethod.POST)
    public Map<String, Object> transLogList(@RequestBody @Valid TradeDataReq tradeDataReq) {
        return transLogService.transLogList(tradeDataReq);
    }

    /**
     * 获取还款明细；
     */
    @RequestMapping(value = "/getRefundDetailInfo", method = RequestMethod.POST)
    public RefundDetailVO getRefundDetailInfo(@RequestBody TransLogForm transLogForm) {
        return transLogService.getRefundDetailInfo(transLogForm);
    }


    //---------------------------------------------------------------------
    // 以下是-参数校验；
    //---------------------------------------------------------------------

    /**
     * 参数校验器；
     */
    public class TradaDataReqValidator implements Validator {

        @Override
        public boolean supports(Class<?> clazz) {
            return TradeDataReq.class.equals(clazz);
        }

        @Override
        public void validate(Object target, Errors errors) {
            TradeDataReq req = (TradeDataReq) target;

            if (req.getTradeBizType() == null) {
                errors.reject("TradeBizType不能为空；");
            }

            if (req.getPageSize() == null || req.getPageSize() < 1) {
                errors.reject("pageSize不能为空，且不小于1；");
            }

            if (TradeBizType.REPAY.equals(req.getTradeBizType())
                    && CollectionUtils.isEmpty(req.getBusinessTypeList())) {
                errors.reject("tradeBizType为REPAY时，businessType不能为空");
            }
        }
    }

    /**
     * 失败订单重建
     * 调用方accountingoperation
     *
     * @param uid
     * @param orderNo
     * @return
     */
    @RequestMapping(value = "/rebuild/lendRecord", method = RequestMethod.POST)
    public RebuildLendRecordResponse transLogList(@RequestParam String uid, @RequestParam String orderNo) {
        if (StringUtils.isEmpty(uid) || StringUtils.isEmpty(orderNo)) {
            throw new CjjClientException(400, "uid或orderNo不能为空");
        }
        return transLogOrderFailedService.rebuildLendRecord(uid, orderNo);
    }

}

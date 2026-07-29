package cn.caijiajia.paymentengine.controller;

import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.request.BankInfoQueryReq;
import cn.caijiajia.paymentengine.common.response.BankInfoQueryResp;
import cn.caijiajia.paymentengine.domain.bo.bank.BankInfoBo;
import cn.caijiajia.paymentengine.service.bank.IBankService;
import cn.caijiajia.paymentengine.util.ConvertUtils;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import io.swagger.annotations.ApiOperation;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/5/9 16:10
 **/
@RequestMapping("/bank")
@RestController
public class BankDataController {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private IBankService bankService;

    @ApiOperation("支持的银行卡列表查询接口")
    @RequestMapping(value = "/getBankList", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = CommonConst.PAYMENT_ENGINE)
    public List<BankInfoQueryResp> getBankList(@Valid @RequestBody BankInfoQueryReq request) {
        List<BankInfoBo> bankInfoList = bankService.queryBankInfo(request);
        List<BankInfoQueryResp> response = ConvertUtils.convertByMapper(bankInfoList, BankInfoQueryResp.class, modelMapper);
        return response;
    }
}

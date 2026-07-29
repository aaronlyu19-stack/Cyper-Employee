package cn.caijiajia.feecalculator.controller;

import cn.caijiajia.feecalculator.common.v2.req.rtngoods.RtnGoodsTrailReq;
import cn.caijiajia.feecalculator.common.v2.resp.rtngoods.RtnGoodsTrailResp;
import cn.caijiajia.feecalculator.service.rtngoodstrial.IRtnGoodsTrialService;
import cn.caijiajia.feecalculator.service.rtngoodstrial.RtnGoodsTrailInput;
import cn.caijiajia.feecalculator.service.rtngoodstrial.RtnGoodsTrialOutput;
import io.swagger.annotations.ApiOperation;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @Auther: houjun
 * @Date: 2020/5/9 14:50
 * @Description:
 */
@RestController
public class RtnGoodsTrailController {
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private IRtnGoodsTrialService rtnGoodsTrialService;

    @PostMapping(value = "/rtnGoodsTrial")
    @ApiOperation(value = "退货试算接口")
    public RtnGoodsTrailResp rtnGoodsTrail(@RequestBody @Valid RtnGoodsTrailReq req) {
        RtnGoodsTrailInput input = modelMapper.map(req, RtnGoodsTrailInput.class);
        RtnGoodsTrialOutput output = rtnGoodsTrialService.rtnGoodsTrial(input);
        return RtnGoodsTrailResp.builder()
                .changedAmountComps(output.getChangedAmountComps())
                .marketRtnGoodsAmt(output.getMarketRtnGoodsAmt())
                .loanRtnGoodsAmt(output.getLoanRtnGoodsAmt())
                .loanRtnGoodsPrincipal(output.getLoanRtnGoodsPrincipal())
                .allReturn(output.getAllReturn()).build();
    }
}

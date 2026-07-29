package cn.caijiajia.paymentengine.controller;

import cn.caijiajia.paymentengine.common.request.BanlanceWithDrawReq;
import cn.caijiajia.paymentengine.common.request.QueryPayTransLogReq;
import cn.caijiajia.paymentengine.common.response.BanlanceWithDrawResp;
import cn.caijiajia.paymentengine.common.response.QueryPayTransLogResp;
import cn.caijiajia.paymentengine.common.vo.PayTransLogVo;
import cn.caijiajia.paymentengine.service.banlance.IBanlanceService;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import io.swagger.annotations.ApiOperation;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/07/07 17:37
 */
@RestController
@RequestMapping("/banlance")
public class BanlanceController {

    @Autowired
    private IBanlanceService banlanceService;
    @Autowired
    private ModelMapper modelMapper;

    /**
     * 溢缴款提现
     * @param banlanceWithDrawReq 请求对象
     * @return 申请结果
     */
    @ApiOperation("溢缴款提现")
    @PostMapping("/withDraw")
    public BanlanceWithDrawResp banlanceWithDraw(@Valid @RequestBody BanlanceWithDrawReq banlanceWithDrawReq){
        return banlanceService.banlanceWithDraw(banlanceWithDrawReq);
    }

    /**
     * 溢缴款提现结果查询
     * @param bizSerial 查询流水号
     * @return 提现结果
     */
    @ApiOperation("溢缴款提现结果查询")
    @GetMapping("/withDrawResult/{bizSerial}")
    public BanlanceWithDrawResp banlanceWithDrawResult(@PathVariable(value = "bizSerial") String bizSerial){
        return banlanceService.banlanceWithDrawResult(bizSerial);
    }

    /**
     * 分页获取交易记录
     * 支持自定义页数
     * 支持自定义每页条数
     * @param req 请求对象
     * @return 记录
     */
    @ApiOperation("分页获取交易记录")
    @RequestMapping(value = "/queryPayTransLog", method = RequestMethod.POST)
    public QueryPayTransLogResp queryPayTransLog(@Valid @RequestBody QueryPayTransLogReq req) {
        PagingResult<PayTransLogVo> result = banlanceService.queryPayTransLog(req);
        //对象转换
        QueryPayTransLogResp resp = modelMapper.map(result, QueryPayTransLogResp.class);
        //记录赋值
        resp.setPayTransLogVoList(result.getRecords());
        return resp;
    }
}

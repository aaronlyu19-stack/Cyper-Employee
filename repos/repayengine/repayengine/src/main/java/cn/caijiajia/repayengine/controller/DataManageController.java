package cn.caijiajia.repayengine.controller;

import cn.caijiajia.repayengine.common.req.*;
import cn.caijiajia.repayengine.common.resp.*;
import cn.caijiajia.repayengine.common.vo.DeductBillVo;
import cn.caijiajia.repayengine.common.vo.RebateBillVo;
import cn.caijiajia.repayengine.common.vo.RefundBillVo;
import cn.caijiajia.repayengine.common.vo.RepayApplyVo;
import cn.caijiajia.repayengine.domain.base.QueryDeductBillDef;
import cn.caijiajia.repayengine.domain.base.QueryRepayApplyDef;
import cn.caijiajia.repayengine.service.datamanage.IDataManageService;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 数据管理接口控制器，提供还款申请、扣款单、返现单和归档查询等后台查询入口。
 *
 * @author liMingLiang
 * @date 2018/11/27
 */
@RestController
@RequestMapping("/data_manage")
@Api(description = "数据管理界面相关操作")
public class DataManageController {

    @Autowired
    private IDataManageService dataManageService;

    @Autowired
    private ModelMapper modelMapper;

    @ApiOperation("获取还款申请记录")
    @RequestMapping(value = "/query/repay_apply", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = "repayengine")
    public QueryRepayApplyResp queryRepayApply(@Valid @RequestBody QueryRepayApplyReq req) {
        QueryRepayApplyDef def = modelMapper.map(req, QueryRepayApplyDef.class);
        PagingResult<RepayApplyVo> result = dataManageService.queryRepayApply(def);
        QueryRepayApplyResp resp = modelMapper.map(result, QueryRepayApplyResp.class);
        resp.setRepayApplyVoList(result.getRecords());
        return resp;
    }

    @ApiOperation("获取扣款处理记录")
    @RequestMapping(value = "/query/deduct_bill", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = "repayengine")
    public QueryDeductBillResp queryDeductBill(@Valid @RequestBody QueryDeductBillReq req) {
        QueryDeductBillDef def = modelMapper.map(req, QueryDeductBillDef.class);
        PagingResult<DeductBillVo> result = dataManageService.queryDeductBill(def);
        QueryDeductBillResp resp = modelMapper.map(result, QueryDeductBillResp.class);
        resp.setDeductBillVoList(result.getRecords());
        return resp;
    }

    @ApiOperation("获取结清返现记录")
    @RequestMapping(value = "/query/refund_bill", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = "repayengine")
    public QueryRefundBillResp queryRefundBill(@Valid @RequestBody QueryRefundBillReq req) {
        PagingResult<RefundBillVo> result = dataManageService.queryRefundBill(req);
        QueryRefundBillResp resp = modelMapper.map(result, QueryRefundBillResp.class);
        resp.setRefundBillVoList(result.getRecords());
        return resp;
    }

//    @ApiOperation("获取优惠返现记录")
//    @RequestMapping(value = "/query/rebate_bill", method = RequestMethod.POST)
//    @LogAopSlice(logBizKey = "repayengine")
//    public QueryRebateBillResp queryRebateBill(@Valid @RequestBody QueryRebateBillReq req) {
//        PagingResult<RebateBillVo> result = dataManageService.queryRebateBill(req);
//        QueryRebateBillResp resp = modelMapper.map(result, QueryRebateBillResp.class);
//        resp.setRebateBillVoList(result.getRecords());
//        return resp;
//    }

    @ApiOperation("获取返现信息")
    @RequestMapping(value = "/query/rebackInfo", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = "repayengine")
    public QueryRebackInfoResp queryRebackInfo(@RequestBody QueryRebackInfoReq req) {
        return dataManageService.queryRebackInfo(req);
    }
}

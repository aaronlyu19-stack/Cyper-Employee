package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.resp.manualdeduction.BankInfoResp;
import cn.caijiajia.accountingoperation.common.resp.recreate.RecreateQueryAssetIdResp;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.loanutil.enums.BankEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2020/03/16 17:04
 */

@Api("AO通用接口")
@RestController
@RequestMapping(value = "/common")
public class AOCommonController {

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @ApiOperation("下载模板")
    @RequestMapping(value = "/downloadTemplate", method = RequestMethod.GET)
    public void downloadTemplate(HttpServletResponse response, @RequestParam("templateType") String templateType) {
        workOrderCommonService.downloadTemplate(response, templateType);
    }

    @ApiOperation("查询资金包列表")
    @RequestMapping(value = "/queryAssetIdList", method = RequestMethod.GET)
    public RecreateQueryAssetIdResp queryAssetIdList(){
        return workOrderCommonService.queryAssetIdList();
    }

    @ApiOperation("查询资方列表")
    @RequestMapping(value = "/queryBankInfo", method = RequestMethod.GET)
    public BankInfoResp queryBankInfo(){
        return workOrderCommonService.queryBankInfo();
    }


}

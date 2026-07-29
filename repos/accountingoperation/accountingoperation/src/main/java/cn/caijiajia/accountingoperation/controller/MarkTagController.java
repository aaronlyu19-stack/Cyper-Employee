package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.bo.tag.TagInfoQueryResp;
import cn.caijiajia.accountingoperation.common.req.tag.TagQueryResultReq;
import cn.caijiajia.accountingoperation.common.resp.tag.TagQueryResultResponse;
import cn.caijiajia.accountingoperation.common.req.TagApplyByPageReq;
import cn.caijiajia.accountingoperation.common.req.TagApplyConfirmReq;
import cn.caijiajia.accountingoperation.common.req.tag.TagOrderReq;
import cn.caijiajia.accountingoperation.common.resp.*;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.MarkTagService;
import cn.caijiajia.standingbook.common.req.assetlabel.QueryAssetLabelListReq;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2019/12/13 16:02
 */

@Api(description = "打标")
@RestController
@RequestMapping(value = "/tag")
public class MarkTagController {
    @Autowired
    private MarkTagService markTagService;

    /**
     * 上传Excel文件
     * 标签组明细类型，BUYBACK_ASSETS：回购标签组-资产标，BUYBACK_SETTLE：回购标签组-结算标
     * @return
     */
    @ApiOperation("上传Excel文件")
    @RequestMapping(value = "/uploadAndSaveFile", method = RequestMethod.POST)
    public UploadAndSaveFileResp uploadAndSaveFile(@RequestParam("file") MultipartFile multipartFile, @RequestParam("tagGroup") String tagGroup, @RequestParam("tagTypeDetail")String tagTypeDetail) {
        return markTagService.uploadAndSaveFile(multipartFile,  tagGroup, tagTypeDetail);
    }

    @ApiOperation("查询上传记录")
    @RequestMapping(value = "/queryTagUploadRecord", method = RequestMethod.GET)
    public TagApplyByPageResp queryTagUploadRecord(@Valid TagApplyByPageReq tagApplyByPageReq){
        return markTagService.queryTagUploadRecord(tagApplyByPageReq);

    }

    @ApiOperation("资产标签查询枚举")
    @RequestMapping(value = "/queryAssetBankList", method = RequestMethod.GET)
    public TagInfoEnumResp queryAssetBankList(){
        return markTagService.queryAssetBankList();

    }

    @ApiOperation("资产标签查询")
    @RequestMapping(value = "/queryTagInfoList", method = RequestMethod.POST)
    public TagInfoQueryResp queryTagInfoList(@Valid @RequestBody QueryAssetLabelListReq queryAssetLabelListReq){
        return markTagService.queryTagInfoList(queryAssetLabelListReq);

    }

    @ApiOperation("上传确认")
    @RequestMapping(value = "/confirmUpload", method = RequestMethod.POST)
    public TagApplyConfirmResp confirmUpload(@RequestBody @Valid TagApplyConfirmReq tagApplyConfirmReq) {
         return markTagService.confirmChargeUp(tagApplyConfirmReq);
    }

    @ApiOperation("下载模板")
    @RequestMapping(value = "/downloadTemplate", method = RequestMethod.GET)
    public void downloadTemplate(HttpServletResponse response, @RequestParam("tagGroup") String tagGroup) {
        markTagService.downloadTemplate(response, tagGroup);
    }

    @ApiOperation("重新校验excel打标数据")
    @RequestMapping(value = "/reValidateExcelTag", method = RequestMethod.GET)
    public void reValidateExcelTag(@RequestParam("batchNo") String batchNo) {
        markTagService.reValidateExcelTag(batchNo);
    }

    @ApiOperation("提交资产打标请求")
    @RequestMapping(value = "/tagOrder", method = RequestMethod.POST)
    public BaseResponse tagOrder(@Valid @RequestBody TagOrderReq tagOrderReq) {
        return markTagService.tagOrder(tagOrderReq);
    }


    @ApiOperation("资产打标结果查询")
    @RequestMapping(value = "/queryTagResult", method = RequestMethod.POST)
    public TagQueryResultResponse queryTagResult(@Valid @RequestBody TagQueryResultReq tagQueryResultReq) {
        return markTagService.queryTagResult(tagQueryResultReq);
    }





}

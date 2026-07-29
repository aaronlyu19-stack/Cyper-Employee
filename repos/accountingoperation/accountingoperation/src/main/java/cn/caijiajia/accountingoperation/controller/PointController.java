package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.bo.point.*;
import cn.caijiajia.accountingoperation.common.resp.point.AdjustQueryResultBo;
import cn.caijiajia.accountingoperation.common.resp.point.AccountQueryResp;
import cn.caijiajia.accountingoperation.common.resp.point.TradeQueryResp;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustService;
import cn.caijiajia.accountingoperation.service.point.PointService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * @description: 积分工单相关
 * @author: xiajiyun
 * @createDate: 2022-10-09 5:50 下午
 */
@Api(description = "积分")
@RestController
@RequestMapping(value = "/point")
public class PointController {

    @Autowired
    private PointService pointService;
    @Autowired
    private AccountAdjustService accountAdjustService;

    @Deprecated
    @ApiOperation("积分账户查询")
    @PostMapping(value = "/account/query")
    public AccountQueryResp accountQuery(@RequestBody @Valid AccountQueryBo accountQueryBo) {
        return pointService.accountQuery(accountQueryBo);
    }

    @Deprecated
    @ApiOperation("积分明细查询")
    @PostMapping(value = "/trade/query")
    public TradeQueryResp tradeQuery(@RequestBody @Valid TradeQueryBo tradeQueryBo) {
        return pointService.tradeQuery(tradeQueryBo);
    }

    @Deprecated
    @ApiOperation("下载模板")
    @RequestMapping(value = "/adjust/download-template", method = RequestMethod.GET)
    public void downloadTemplate(HttpServletResponse response) {
        pointService.downloadTemplate(Constants.DOWNLOAD_TEMPLATE_TYPE, response);
    }

    @Deprecated
    @ApiOperation("上传附件-调整用户")
    @PostMapping(value = "/adjust/upload-file/user", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String uploadAndSaveFile(@RequestPart("file") MultipartFile multipartFile,
                                    @RequestParam("adjustDirection") String adjustDirection) {
        return pointService.uploadAndSaveFile(multipartFile, adjustDirection);
    }

    @Deprecated
    @ApiOperation("上传附件-调整证明")
    @PostMapping(value = "/adjust/upload-file/prove", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String uploadFile(@RequestPart(value = "file") MultipartFile multipartFile) {
        return accountAdjustService.uploadFile(multipartFile);
    }

    @Deprecated
    @ApiOperation("发起积分调整工单")
    @PostMapping(value = "/adjust/start-work-order")
    public void startWorkOrder(@RequestBody @Valid StartWorkOrderBo startWorkOrderBo) {
        pointService.startWorkOrder(startWorkOrderBo);
    }

    @Deprecated
    @ApiOperation("积分发放记录-查询")
    @PostMapping("/adjust/query")
    public AdjustQueryResultBo adjustQuery(@RequestBody @Valid AdjustQueryBo adjustQueryBo) {
        return pointService.adjustQuery(adjustQueryBo);
    }

    @Deprecated
    @ApiOperation("积分发放明细")
    @GetMapping("/adjust/query-detail")
    public List<QueryDetailBo> adjustQueryDetail(@RequestParam("workOrderNo") String workOrderNo) {
        return pointService.adjustQueryDetail(workOrderNo);
    }

    @Deprecated
    @ApiOperation("工单任务状态下拉框")
    @GetMapping("/adjust/status-option")
    public Map<String, String> statusOption() {
        return pointService.statusOption();
    }

}

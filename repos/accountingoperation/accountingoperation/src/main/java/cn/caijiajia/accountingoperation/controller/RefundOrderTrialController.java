package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.resp.RefundTrialAOResp;
import cn.caijiajia.accountingoperation.service.RefundOrderTrialService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * date 2020/2/13
 * time 上午11:15
 *
 * @author lilongsheng
 */
@Api("退款数据导出")
@RestController
@RequestMapping(value = "/export")
public class RefundOrderTrialController {
    @Autowired
    private RefundOrderTrialService refundOrderTrialService;

    @ApiOperation("退款查询订单号上传")
    @RequestMapping(value = "/upload_attachment", method = RequestMethod.POST)
    public RefundTrialAOResp uploadAttachment(@RequestParam("file") MultipartFile multipartFile) {
        return refundOrderTrialService.uploadAttachment(multipartFile);

    }
}

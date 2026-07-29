package cn.caijiajia.channelcore.controller.controller;
import java.util.Date;
import java.util.List;


import cn.caijiajia.bizflow.client.job.BizFlowShardingRestoreJob;
import cn.caijiajia.channelcore.components.api.CreditApiService;
import cn.caijiajia.channelcore.components.common.ChannelApiTemplateService;
import cn.caijiajia.channelcore.components.common.SecurityService;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditContext;
import cn.caijiajia.channelcore.components.service.credit.CreditConverter;
import cn.caijiajia.channelcore.components.service.notify.NotifyIntegrationService;
import cn.caijiajia.channelcore.constants.channelfront.FunctionCodeEnum;
import cn.caijiajia.channelcore.controller.job.*;
import cn.caijiajia.channelcore.repository.entity.UserApplyLog;
import cn.caijiajia.channelcore.repository.settlerule.UserApplyLogRepo;
import cn.caijiajia.channelcore.req.ChannelRequest;
import cn.caijiajia.channelcore.resp.ChannelResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;


/**
 * @Author: Xia Yu
 * @Description: 授信请求接口
 * @Date:Create: in 2024/8/12 15:19
 */
@Api(value = "授信")
@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private DataFixJob dataFixJob;

    @Autowired
    private HBFilePushJob hbFilePushJob;
    @Autowired
    private CreditConverter creditConverter;
    @Autowired
    private SecurityService securityService;
    @Autowired
    private NotifyIntegrationService notifyIntegrationService;

    @Autowired
    private DataMigrateJob dataMigrateJob;

    @Autowired
    private SyncFileRequestJob syncFileRequestJob;

    @Autowired
    private FixLendDataJob fixLendDataJob;

    @Autowired
    private FixCreditDataJob fixCreditDataJob;

    /**
     * 对外提供授信提交功能
     */
    @ApiOperation(value = "授信申请")
    @RequestMapping(value = "/encrypt", method = RequestMethod.POST)
    public ChannelResp apply(@RequestBody @Valid ChannelResp channelResp) {
        ChannelRequest channelRequest = new ChannelRequest();
        channelRequest.setChannel("HB");
        return securityService.encrypt(channelResp, channelRequest.getChannel(), ChannelResp.class);
    }

    @Autowired
    private UserApplyLogRepo userApplyLogRepo;
    @ApiOperation(value = "授信申请")
    @RequestMapping(value = "/sql", method = RequestMethod.POST)
    public void apply() {
        UserApplyLog userApplyLog = new UserApplyLog();
        userApplyLog.setId(0L);
        userApplyLog.setSerial("s");
        userApplyLog.setCuid("s");
        userApplyLog.setUid("s");
        userApplyLog.setChannel("");
        userApplyLog.setLawId("");
        userApplyLog.setApplyInfo("");
        userApplyLog.setStatus("");
        userApplyLog.setMessage("");
        userApplyLog.setExtInfo("");
        userApplyLog.setCreatedAt(new Date());
        userApplyLog.setUpdatedAt(new Date());
        userApplyLog.setCode("");
        userApplyLogRepo.save(userApplyLog);
    }

    @ApiOperation(value = "授信申请")
    @RequestMapping(value = "/sql/query", method = RequestMethod.POST)
    public void query() {

        List<UserApplyLog> all = userApplyLogRepo.findAll();
        System.out.println(all);
    }


    @Autowired
    private ChannelFrontBizFlowShardingRestoreJob bizFlowShardingRestoreJob;

    @PostMapping(value = "bizFlowShardingRestoreJob")
    public void bizFlowShardingRestoreJob(String externalData) {
        bizFlowShardingRestoreJob.execute(externalData);
    }

    @PostMapping(value = "notifyChannelMessage")
    public void notifyChannelMessage(@RequestBody CreditContext context) {
        notifyIntegrationService.notifyChannelMessage(context.getCreditApplyInfoBo(), context.getConfigBo(), FunctionCodeEnum.APPLY_AUDITING.getCode(), (CreditApplyInfoBo k) -> creditConverter.convertNotify(k));

    }

    /**
     * hb文件推送
     * @param data 请求参数
     */
    @RequestMapping(value = "/hbFilePushJob", method = RequestMethod.POST)
    @ResponseBody
    public void filePushJob(@RequestBody String data) {
        hbFilePushJob.execute(data);
    }


    /**
     * 文件推送
     * @param data 请求参数
     */
    @RequestMapping(value = "/dataMigrateJob", method = RequestMethod.POST)
    @ResponseBody
    public void dataMigrateJob(@RequestBody String data) {
        dataMigrateJob.execute(data);
    }

    /**
     * 文件推送
     * @param data 请求参数
     */
    @RequestMapping(value = "/dataFixJob", method = RequestMethod.POST)
    @ResponseBody
    public void dataFixJob(@RequestBody String data) {
        dataFixJob.execute(data);
    }

    /**
     * 文件推送
     * @param data 请求参数
     */
    @RequestMapping(value = "/syncFileRequestJob", method = RequestMethod.POST)
    @ResponseBody
    public void syncFileRequestJob(@RequestBody String data) {
        syncFileRequestJob.execute(data);
    }

    /**
     * 修复数据
     * @param data 请求参数
     */
    @RequestMapping(value = "/fixLendDataJob", method = RequestMethod.POST)
    @ResponseBody
    public void FixLendDataJob(@RequestBody String data) {
        fixLendDataJob.execute(data);
    }

    /**
     * 修复数据
     * @param data 请求参数
     */
    @RequestMapping(value = "/fixCreditDataJob", method = RequestMethod.POST)
    @ResponseBody
    public void fixCreditDataJob(@RequestBody String data) {
        fixCreditDataJob.execute(data);
    }
}

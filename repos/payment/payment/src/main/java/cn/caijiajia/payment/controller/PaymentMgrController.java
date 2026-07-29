package cn.caijiajia.payment.controller;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.payment.common.bo.SignContractPaymentTransBo;
import cn.caijiajia.payment.common.bo.input.SignLogInput;
import cn.caijiajia.payment.common.bo.output.SignLogOutput;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.BizLogMonitorConstant;
import cn.caijiajia.payment.common.constant.ReadOldTableDataStatisticsLog;
import cn.caijiajia.payment.common.req.QueryTransLogReq;
import cn.caijiajia.payment.common.req.SignContractAndValidationCardReq;
import cn.caijiajia.payment.common.req.SignLogReq;
import cn.caijiajia.payment.common.resp.PageResp;
import cn.caijiajia.payment.common.resp.SignLogResp;
import cn.caijiajia.payment.common.resp.TransLogListResp;
import cn.caijiajia.payment.domain.bo.common.decision.input.ChannelSupportBankNameListInput;
import cn.caijiajia.payment.domain.bo.common.decision.output.ChannelSupportBankNameListOutput;
import cn.caijiajia.payment.form.QueryMessageInfoForm;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.common.TransLogService;
import cn.caijiajia.payment.service.common.factory.DecisionServiceFactory;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.dao.TransService;
import cn.caijiajia.payment.service.datamanage.TransMessageService;
import cn.caijiajia.payment.vo.PageInfoVo;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Created by Panyuanyuan on 2017/9/22.
 */
@Slf4j
@RestController
@RequestMapping("/paymentMgr")
@Validated
@Api(value = "支付管理业务")
public class PaymentMgrController {

    @Autowired
    private TransService transService;

    @Autowired
    private TransMessageService transMessageService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private DecisionServiceFactory decisionServiceFactory;

    /**
     * 根据渠道,日期,交易流水号查询用户信息
     *
     * @param channel
     * @param date
     * @param transSerial
     * @return
     */
    @RequestMapping(value = "/getUser", method = RequestMethod.GET)
    public List<Object> getUserInfoByTrans(@NonNull String channel, @NonNull @DateTimeFormat(pattern = "yyyy-MM-dd") Date date, @NonNull String transSerial) {
        return transService.selectUserInfoByTransV2(channel, date, transSerial, ParameterThreadLocal.getEnterpriseValues());
    }

    /**
     * 获取失败消息列表
     *
     * @param form
     * @return
     */
    @RequestMapping(value = "/paging", method = RequestMethod.GET)
    public PageInfoVo getPaging(@SpringQueryMap QueryMessageInfoForm form) {
        return transMessageService.getFailedMessageList(form);
    }

    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @ApiOperation(value = "签约记录查询")
    @RequestMapping(value = "/signLog", method = RequestMethod.POST)
    public SignLogResp getSignLog(@RequestBody @Valid SignLogReq signLogReq) {

        SignLogOutput signLogOutput = transLogService.getSignLog(modelMapper.map(signLogReq, SignLogInput.class));
        if (signLogOutput != null) {
            return modelMapper.map(signLogOutput, SignLogResp.class);
        }
        return null;
    }

    @RequestMapping(value = "/channelSupportBankNameList", method = RequestMethod.GET)
    public List<String> getChannelSupportBankNameList(){
        String uid = ParameterThreadLocal.getUid();
        if (configSmartFunctions.isSwitchOn(FunSwitchCode.CHANNEL_SUPPORT_BANK_NAME_LIST_SWITCH, uid)) {
            log.info("用户从bizflow获取支持的银行名称列表：{}", uid);
            return getChannelSupportBankNameListByBizFlow();
        }

       Map<String,Object> payRouter=configs.getPayRouter();
       List list=new ArrayList<>();
       if(MapUtils.isEmpty(payRouter)){
           return list;
       }

       Object childrenNode=payRouter.get("children");
       if(childrenNode==null){
           return list;
       }

       JSONArray jsonArray=JSON.parseArray(childrenNode.toString());

        for (int i = 0; i < jsonArray.size(); i++) {
            JSONArray propertiesNode = jsonArray.getJSONObject(i).getJSONArray("properties");
            if (propertiesNode == null || propertiesNode.size() != 3) {
                continue;
            }
            if ("$bankName".equals(propertiesNode.getString(0))) {
               String bankNames=propertiesNode.getString(2);
               if(StringUtils.isBlank(bankNames)){
                   continue;
               }
               if(bankNames.contains(",")){
                   list.addAll(Arrays.asList(StringUtils.split(bankNames,",")));
               }else{
                   list.add(bankNames);
               }

            }
        }
        return  list;
    }

    /**
     * 从蚁盾获取支持的银行名称列表失败
     * @return
     */
    private List<String> getChannelSupportBankNameListByBizFlow() {
        try {
            ChannelSupportBankNameListInput input = new ChannelSupportBankNameListInput();
            input.setChannelType("DEFAULT");
            ChannelSupportBankNameListOutput output = decisionServiceFactory
                    .getChannelSupportBankNameListDecisionService().execute(input);
            if (StringUtils.isEmpty(output.getBankNames())){
                return Collections.emptyList();
            }
            return Lists.newArrayList(StringUtils.split(output.getBankNames(), ","));
        } catch (Exception e) {
            log.warn("从蚁盾获取支持的银行名称列表失败", e);
        }
        return configs.getChannelRouterConfig().getDefaultSupportBankNameList();
    }

    /**
     * 查询交易流水记录
     *
     * @param req
     * @return
     */
    @ApiOperation("查询交易流水记录")
    @RequestMapping(value = "/getTransLogList", method = RequestMethod.POST)
    public TransLogListResp getTransLogList(@RequestBody @Valid QueryTransLogReq req) {
        if (req.getPageNum() == 0) {
            req.setPageNum(1);
        }

        if (req.getPageSize() == 0) {
            req.setPageSize(10);
        }

        log.info(ReadOldTableDataStatisticsLog.LOG_PRE + "PaymentMgrController getTransLogList paymentTrans req={}", JSONObject.toJSONString(req));
        return transLogService.getTransLogList(req);
    }


    /**
     * 签约验卡交易流水记录列表
     * @param req
     * @return
     * @author wangyifei
     */
    @ApiOperation("签约验卡交易流水记录列表")
    @RequestMapping(value = "/signContract/getPaymentTransList", method = RequestMethod.POST)
    public PageResp<SignContractPaymentTransBo> getSignContractPaymentTransList(@RequestBody @Valid SignContractAndValidationCardReq req) {
        // 签约验卡交易流水记录列表
        return transLogService.getSignContractPaymentTransList(req);
    }
}

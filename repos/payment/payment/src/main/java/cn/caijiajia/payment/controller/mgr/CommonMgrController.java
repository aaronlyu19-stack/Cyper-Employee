package cn.caijiajia.payment.controller.mgr;

import java.util.ArrayList;
import java.util.List;

import javax.validation.Valid;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.CommonMgrConfig;
import cn.caijiajia.payment.common.req.MgrLogReq;
import cn.caijiajia.payment.common.resp.CommonMgrConfResp;
import cn.caijiajia.payment.common.resp.MrgLogResp;
import cn.caijiajia.payment.common.resp.PageResp;
import cn.caijiajia.payment.domain.bo.manage.mgr.MgrLogBo;
import cn.caijiajia.payment.service.manage.LogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.ObjectUtils;
import org.modelmapper.ModelMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Api(value = "payment通用接口")
@RestController
@Validated
public class CommonMgrController {

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private LogService logService;
    @Autowired
    private ModelMapper modelMapper;

    @ApiOperation(value = "获取payment中的配置信息和枚举信息")
    @GetMapping(value = "/common/config")
    public CommonMgrConfResp getPaymentCommonConf(){
        CommonMgrConfig mgrCommonConfig = paymentConfigs.getMgrCommonConfig();
        if (ObjectUtils.isEmpty(mgrCommonConfig)){
            return new CommonMgrConfResp();
        }
        return buildCommonConfResp(mgrCommonConfig);
    }

    @ApiOperation(value = "获取支付管理哦诶值修改日志列表")
    @PostMapping(value = "/log/list")
    public PageResp<MrgLogResp> getLogList(@RequestBody @Valid MgrLogReq logListReq){
        MgrLogBo logListBo =  modelMapper.map(logListReq, MgrLogBo.class);

        PageResp<MgrLogBo> logListBoPageResp = logService.getLogList(logListBo);
        List<MrgLogResp> logListRespList = new ArrayList<>(logListBoPageResp.getPageNum());

        logListBoPageResp.getData().forEach(bo ->{
            MrgLogResp logListResp = modelMapper.map(bo, MrgLogResp.class);
            // 不这样设置，日志顺序会打乱
            logListResp.setBefore(bo.getBefore());
            logListResp.setAfter(bo.getAfter());
            logListRespList.add(logListResp);
        });
        return PageResp.<MrgLogResp>builder()
                .pageNum(logListBoPageResp.getPageNum())
                .total(logListBoPageResp.getTotal())
                .data(logListRespList)
                .totalPage(logListBoPageResp.getTotalPage())
                .build();
    }

    private CommonMgrConfResp buildCommonConfResp(CommonMgrConfig mgrCommonConfig){
        CommonMgrConfResp commonConfResp = new CommonMgrConfResp();
        commonConfResp.setExclude(mgrCommonConfig.getExcludePayChannel());
        commonConfResp.setChannelBizTypeEnumMappingBoList(mgrCommonConfig.getChannelBizTypeEnumMappingList());
        commonConfResp.setMerchantSubjectEnumMappingBoList(mgrCommonConfig.getMerchantSubjectEnumMappingList());
        commonConfResp.setPaymentTransEnumMappingBoList(mgrCommonConfig.getPaymentTransEnumMappingList());
        commonConfResp.setSignCardVerificationEnumMappingBoList(mgrCommonConfig.getSignCardVerificationEnumMappingList());
        commonConfResp.setResultEnumMappingBoList(mgrCommonConfig.getResultEnumMappingList());
        commonConfResp.setSettlementTimeEffectuateEnumList(mgrCommonConfig.getSettlementTimeEffectuateEnumList());
        commonConfResp.setPayCapacityEnumList(mgrCommonConfig.getPayCapacityEnumList());
        return commonConfResp;
    }



}

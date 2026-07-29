package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.submit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendSubmitInBo;
import cn.caijiajia.channelcore.service.common.lend.impl.LendSubmitServiceImpl;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;


/**
 * @author wuxiaoxing
 * @date 2022/10/26 16:02
 */
@Slf4j
@Component("lendSubmitInitProcess004")
public class LendSubmitInitProcess004 extends BaseChannelProcess {

    @Resource
    private LendSubmitServiceImpl lendSubmitServiceImpl;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        String processHandleSource = FactsUtils.getFactsString(processContext.getFacts(), BizFact.PROCESS_HANDLE_SOURCE.getCode());
        if(StringUtils.isBlank(processHandleSource)){
            return createCallbackProcessResult("流程请求来源非设定来源，callback");
        }
        String asynHandle = FactsUtils.getFactsString(processContext.getFacts(), BizFact.ASYN_HANDLE.getCode());
        if("Y".equals(asynHandle)){
            processContext.getFacts().put(BizFact.ASYN_HANDLE.getCode(),"N");
            return createSuccessProcessResult();
        }
        LendSubmitRequest request = bizContext.getLendSubmitRequest();
        LendRouteOutBo lendRouteOutBo = bizContext.getLendRouteOutBo();
        String channel = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CHANNEL.getCode());
        BindCard bindCard = bizContext.getBindCard();
        LendSubmitInBo lendSubmitReq = buildLendSubmitInBo(request,lendRouteOutBo,bizContext.getUserInfo(),channel, bizContext);
        lendSubmitServiceImpl.lendSubmitV2(lendSubmitReq,lendRouteOutBo,bindCard,processContext);
        return callbackProcessAndRemoveSource(processContext,"借款初始化，转异步处理");
    }

    private LendSubmitInBo buildLendSubmitInBo(LendSubmitRequest request, LendRouteOutBo lendRouteOutBo,
                                               UserInfo userInfo, String channel, BizContext bizContext){

        LendSubmitInBo lendSubmitReq = LendSubmitInBo.builder()
                .name(userInfo.getName())
                .channel(channel)
                .serial(request.getThirdOrderNo())
                .cardNo(request.getBankCard())
                .mobile(userInfo.getMobile())
                .principal(request.getAmount())
                .stage(request.getStage())
                .uid(userInfo.getUid())
                .cuid(userInfo.getCuid())
                .lendPurpose(request.getLoanPurpose())
                .extInfo(request.getExtInfo())
                .extendInfo(request.getExtendInfo())
                .originRequest(request.getOriginRequest())
                .bankArea(request.getBankArea())
                .userBaseInfoBO(request.getUserBaseInfoBO())
                .identificationInfoBO(request.getIdentificationInfoBO())
                .contactInfoBO(request.getContactInfoBO())
                .lbsInfoBO(request.getLbsInfoBO())
                .chooseEquityLend(request.getChooseEquityLend())
                .channelEquityOrderNo(request.getChannelEquityOrderNo())
                .lendToken(request.getLendToken())
                .productCode(bizContext.getProductCode())
                .equityToken(bizContext.getEquityToken())
                .equityCode(bizContext.getEquityCode())
                .build();
        //由于le提交轻资产订单借款用途是透传，所以临时指定洋钱罐为数字
        if(ApiBusinessTypeEnum.API_LIGHT.name().equals(lendRouteOutBo.getLendAccountType())){
            lendSubmitReq.setLendPurpose("1");
        }

        return lendSubmitReq;
    }

    @Override
    public String getName() {
        return "借款初始化";
    }
}

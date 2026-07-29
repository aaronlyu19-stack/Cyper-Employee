package cn.caijiajia.channelcore.difference.zhongan.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.entity.mqdto.ZhonganCreditResultNotifyBo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.utilities.json.JsonPathBuildUtils;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Map;

import static cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant.RouteName_Code;

/**
 * 众安结果推送处理器
 */
@RabbitMqHandler(routeName = RouteName_Code,routeKey = "channelcore.queue.asset.auditResult",describe = "【消息】众安授信资方审核结果通知")
public class ZhonganCreditAssetResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditAssetResultRabbitMqRequest, RabbitMqProcessResponse> {
	
	private static final String CONTEXT_USER_APPLY = "lendSubmitHandlerService_request_context_userApply";
    @Resource
    private ICreditResultService creditResultService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private CommonService commonService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Override
    public void verifyParameter(CreditAssetResultRabbitMqRequest request) {
    	logger.info("众安接收授信资方审核结果消息:{}", JSON.toJSON(request));
    	String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        if ( null == channelParam ) {
        	logger.warn("众安接收授信资方审核结果->非api渠道:{}..",channel);
            throw new TerminationException(RabbitMqProcessResponse.builder().build());
        }
        UserApplyLog userApplylog=userApplyLogWrapMapper.getUserApplyLogByUidLatest(request.getUid(),channel);
        if( null == userApplylog ){
        	logger.warn("众安ualog数据不存在 uid:{}",request.getUid());
        	throw new TerminationException(RabbitMqProcessResponse.builder().build());
        }
        UserApply ua = creditQueryService.getUserApply(request.getUid(),channel);
        HttpReqContextLocal.get().refreshArgument(CONTEXT_USER_APPLY, ua);
    }

    @Override
    public RabbitMqProcessResponse handle(CreditAssetResultRabbitMqRequest request) {
    	String channel = HttpReqContextLocal.getChannel();
    	UserApply ua = (UserApply) HttpReqContextLocal.getArgs().get(CONTEXT_USER_APPLY);
        // 终态 不回调
        if(CreditStatusEnum.ACCEPTED.name().equals(ua.getStatus()) || CreditStatusEnum.DENIED.name().equals(ua.getStatus())){
            logger.info("众安接收授信资方审核结果无需处理");
            return RabbitMqProcessResponse.builder().build();
        }
    	//轻资产更新授信结果和额度
        UserApiAccountOutBo userApiAccount = creditResultService.auditResultMqProcess(request,ua);
        /////////////异步进件新加逻辑////////////////
        UserApplyLog userApplyLog=userApplyLogWrapMapper.getUserApplyLogByUidLatest(request.getUid(),channel);
        if(null==userApplyLog){
            return RabbitMqProcessResponse.builder().build();
        }
        String creditApplyTime= JsonPathBuildUtils.read(userApplyLog.getApplyInfo(),"channelParams.creditApplyTime","");
        ZhonganCreditResultNotifyBo notifyBo = ZhonganCreditResultNotifyBo.builder().build();
        notifyBo.setProductCode("HB");
        notifyBo.setThirdUserNo(userApplyLog.getCuid());
        notifyBo.setCreditApplyNo(userApplyLog.getSerial());
        notifyBo.setCreditApplyTime(creditApplyTime);
        notifyBo.setChannelNo("DL-ZAXD001");

        if(userApiAccount==null || CreditStatusEnum.DENIED.name().equals(request.getResult())) {
            //授信拒绝
            notifyBo.setStatus("2");
            notifyBo.setResultMsg("审核不通过");
        }else if(CreditStatusEnum.ACCEPTED.name().equals(request.getResult())){
            notifyBo.setStatus("3");
            notifyBo.setCreditAmount(NumberUtil.divide(userApiAccount.getAclLimit(),100));
            notifyBo.setAvailableAmount(NumberUtil.divide(userApiAccount.getAclAvailableLimit(),100));
            notifyBo.setQuotaInvalidDate(ZhonganSystemConstant.CREDIT_VALIDATE_TIME);
        }else{
            //授信中
            notifyBo.setStatus("1");
        }
        //通知第三方
        commonService.egressPost(channel, "creditResultNotify", notifyBo, null);

        return RabbitMqProcessResponse.builder().build();

    }


    @Override
    public Object convertToDo(Request request) {
        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }

}

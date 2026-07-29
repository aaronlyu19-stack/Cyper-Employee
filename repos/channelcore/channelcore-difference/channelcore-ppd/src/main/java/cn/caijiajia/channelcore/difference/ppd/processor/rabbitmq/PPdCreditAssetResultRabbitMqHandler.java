package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import static cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant.RouteName_Code;
import java.util.List;
import javax.annotation.Resource;
import org.apache.commons.collections.CollectionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit.PPdCreditResultNotifyBo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.common.credit.ICreditAssetResultService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.utils.NumberUtil;

/**
 * 拍拍贷结果推送处理器
 */
@RabbitMqHandler(routeName = RouteName_Code,routeKey = "channelcore.queue.asset.auditResult",describe = "【消息】拍拍贷授信资方审核结果通知")
public class PPdCreditAssetResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditAssetResultRabbitMqRequest, RabbitMqProcessResponse> {
	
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
    UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Resource
    private ICreditAssetResultService creditAssetResultService;
    @Resource
    private UserApplyMapper userApplyMapper;
    @Resource
    private IAccountService accountService;

    @Override
    public void verifyParameter(CreditAssetResultRabbitMqRequest request) {
    	logger.info("拍拍贷接收授信资方审核结果消息:{}", JSON.toJSON(request));
    	String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        if ( null == channelParam ) {
        	logger.warn("拍拍贷接收授信资方审核结果->非api渠道:{}..",channel);
            throw new TerminationException(RabbitMqProcessResponse.builder().build());
        }
        UserApplyLog userApplylog=userApplyLogWrapMapper.getUserApplyLogByUidLatest(request.getUid(),channel);
        if( null == userApplylog ){
        	logger.warn("拍拍贷ualog数据不存在 uid:{}",request.getUid());
        	throw new TerminationException(RabbitMqProcessResponse.builder().build());
        }
        UserApply ua = creditQueryService.getUserApply(request.getUid(),channel);
        /*if(CreditStatusEnum.ACCEPTED.name().equals(ua.getStatus()) 
        		|| CreditStatusEnum.DENIED.name().equals(ua.getStatus())){
            logger.info("拍拍贷接收授信资方审核结果无需处理");
            throw new TerminationException(RabbitMqProcessResponse.builder().build());
        }*/
        HttpReqContextLocal.get().refreshArgument(CONTEXT_USER_APPLY, ua);
    }

    @Override
    public RabbitMqProcessResponse handle(CreditAssetResultRabbitMqRequest request) {
    	String channel = HttpReqContextLocal.getChannel();
    	UserApply ua = (UserApply) HttpReqContextLocal.getArgs().get(CONTEXT_USER_APPLY);
    	JSONObject channelParam = configsUtil.getChannelParam(channel);
        PPdCreditResultNotifyBo notifyBo = new PPdCreditResultNotifyBo();
        UserApiAccountOutBo userApiAccount = creditResultService.auditResultMqProcess(request,ua);
        //获取最新更新时间
        ua = creditQueryService.getUserApply(ua.getUid(),channel);
        notifyBo.setOrderNo(ua.getSerial());//	订单编号
        if(userApiAccount==null || CreditStatusEnum.DENIED.name().equals(request.getResult())) {
            //授信拒绝
            notifyBo.setCreditStatus(1);//	授信状态	int	否	0=额度授信中，1=授信拒绝（不可重新进件），2=授信成功，3=额度失效，可重新进件（包括初审未获额但超过拒绝期的用户）4=授信拒绝（资料不全等原因被拒，合作方允许重新进件时，返回该状态）
            notifyBo.setCreditTime(ua.getUpdatedAt().getTime()/1000);//	授信时间	timestamp	是	credit_status=1或2时必传，时间戳，单位：秒；
//            notifyBo.setCanApplyTime(CANN_APPLY_TIME);//	可再次进件申请时间	timestamp	是	credit_status = 3,4时必传，时间戳，秒；
            notifyBo.setRejectReason("审核不通过");//授信拒绝原因	string	是	credit_status=1时，必传

        }else if(CreditStatusEnum.ACCEPTED.name().equals(request.getResult())){
            notifyBo.setCreditStatus(2);//	授信状态	int	否	0=额度授信中，1=授信拒绝（不可重新进件），2=授信成功，3=额度失效，可重新进件（包括初审未获额但超过拒绝期的用户）4=授信拒绝（资料不全等原因被拒，合作方允许重新进件时，返回该状态）
            //授信成功
            notifyBo.setCreditTime(ua.getUpdatedAt().getTime()/1000);//	授信时间	timestamp	是	credit_status=1或2时必传，时间戳，单位：秒；
            notifyBo.setTotalAmount(userApiAccount.getAclLimit());//	授信总额度	float	是	1.credit_status=2时，必传2.保留小数点后四位，单位：元
            notifyBo.setAvailableAmount(userApiAccount.getAclAvailableLimit());//	最大可借额度	float	是	1.credit_status=2时，必传2.保留小数点后四位，单位：元
            notifyBo.setMinAvailableAmount(50000);//	最小可借额度	float	是	1.credit_status=2时，必传2.保留小数点后四位，单位：元
            JSONArray jsonArray =channelParam.getJSONArray("stageList");
            if(CollectionUtils.isNotEmpty(jsonArray)){
                List<Integer> loanTerm=jsonArray.toJavaList(Integer.class);
                notifyBo.setLoanTermOption(JSONObject.toJSONString(loanTerm));//	审批范围-期数	string	否	string需要按照如”[1,2,3]”格式返回
                notifyBo.setHighestPeriod(NumberUtil.max(loanTerm));//	最高可选期数	int	是	credit_status=2时，必传
            }
        }else{
            //授信中
            notifyBo.setCreditStatus(0);//	授信状态	int	否	0=额度授信中，1=授信拒绝（不可重新进件），2=授信成功，3=额度失效，可重新进件（包括初审未获额但超过拒绝期的用户）4=授信拒绝（资料不全等原因被拒，合作方允许重新进件时，返回该状态）
        }

        //通知第三方
        PPdNotifOutDTO outDto =commonService.egressPost(channel, "creditResultNotify", notifyBo, PPdNotifOutDTO.class);
        if (outDto.getCode() != 200) {
            logger.warn("授信结果通知拍拍贷返回结果非成功,授信id:{}code:{},msg:{}",request.getLawId(),outDto.getCode(),outDto.getMsg());
            throw new ServiceException(new RuntimeException(outDto.getMsg()));
        }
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

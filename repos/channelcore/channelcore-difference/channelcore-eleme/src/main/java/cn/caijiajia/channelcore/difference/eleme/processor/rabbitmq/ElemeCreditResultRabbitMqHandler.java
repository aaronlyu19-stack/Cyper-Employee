package cn.caijiajia.channelcore.difference.eleme.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.PipelineTaskInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.eleme.constants.ElemeSystemConstant;
import cn.caijiajia.channelcore.difference.eleme.entity.mqdto.ElemeCreditResultNotifyBo;
import cn.caijiajia.channelcore.difference.eleme.entity.mqdto.ElemeNotifOutDTO;
import cn.caijiajia.channelcore.difference.eleme.enums.RespElemeSysCode;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.List;

/**
 * 饿了么授信结果推送处理器
 */
@Slf4j
@RabbitMqHandler(routeName = ElemeSystemConstant.ROUTENAME_CODE, routeKey = "channelcore.queue.auditResultMsg", describe = "【消息】饿了么授信结果通知")
public class ElemeCreditResultRabbitMqHandler extends AbsRabbitmqHandlerService<CreditResultRabbitMqRequest, RabbitMqProcessResponse> {
    public static final String VALIDATE_TIME = "2099-01-01";
    @Resource
    private ICreditResultService creditResultService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private CommonService commonService;
    @Resource
    private PipelineTaskInfoWrapMapper pipelineTaskInfoWrapMapper;
    @Resource
    private IUserService userService;
    @Resource
    UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Override
    public void verifyParameter(CreditResultRabbitMqRequest request) throws BizException {

    }

    @Override
    public RabbitMqProcessResponse handle(CreditResultRabbitMqRequest request) throws ServiceException {
        logger.info("饿了么接收授信结果消息:{}", JSONObject.toJSON(request));
        String channel = HttpReqContextLocal.getChannel();
        String uid = request.getUid();

        UserApply ua = creditQueryService.getUserApply(uid, channel);
        if (null == ua) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }

        //修改授信结果
        try {
            creditResultService.updateCreditStatus(ua.getId(), request.getResult(), request.getUid(), channel);
        } catch (ServiceException e) {
            logger.warn("授信通过,开户失败.channel={},uid={}", channel, request.getUid(), e);
            return RabbitMqProcessResponse.builder().build();
        }
        ElemeCreditResultNotifyBo notifyBo = ElemeCreditResultNotifyBo.builder().build();
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(ua.getUid(), channel);
        //封装授信查询数据体
        notifyBo.setUserId(queryCreditResponse.getUserId());
        notifyBo.setCreditNo(queryCreditResponse.getLawId());
        if (RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            notifyBo.setCreditApplyResult(true);
            notifyBo.setCreditLimit(queryCreditResponse.getLimit());
            notifyBo.setCreditSubmitTime(DateUtil.convertStandardString(ua.getCreatedAt()));
            List<Float> loanRates = queryCreditResponse.getLoanRate();
            notifyBo.setCreditYearInterest(String.format("%.2f",loanRates.get(loanRates.size() - 1)*100));
            notifyBo.setAccountStatus("NORMAL");
        }

        if (RespChannelCoreCode.STATUS_P.getCode().equals(queryCreditResponse.getResult())) {
            //授信中
        }

        if (RespChannelCoreCode.STATUS_F.getCode().equals(queryCreditResponse.getResult())) {
            notifyBo.setCreditApplyResult(false);
            notifyBo.setRejectCode("RISK_REJECTED");
            notifyBo.setRejectReason("风控拒绝");
            notifyBo.setNextApplyDate(VALIDATE_TIME);
        }

        //通知第三方
        ElemeNotifOutDTO notifOut = commonService.egressPost(channel, "creditResultNotify", notifyBo, ElemeNotifOutDTO.class);
        if (notifOut == null || !RespElemeSysCode.SUCCESS.getCode().equals(notifOut.getCode())) {
            throw new ServiceException(new RuntimeException(notifOut.getMessasge()));
        }
        return convertToDto(null);
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }


}

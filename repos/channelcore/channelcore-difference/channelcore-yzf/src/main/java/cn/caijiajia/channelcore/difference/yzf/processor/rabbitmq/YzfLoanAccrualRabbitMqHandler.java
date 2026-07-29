package cn.caijiajia.channelcore.difference.yzf.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.entity.mqdto.YzfLimitChangeNotifyBo;
import cn.caijiajia.channelcore.difference.yzf.entity.mqdto.YzfNotifOutDTO;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LoanAccrualRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.LimitChangeEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@RabbitMqHandler(routeName = YzfSystemConstant.RouteName_Code, routeKey = "channelcore.queue.loanCalc", describe = "【消息】翼支付单计提动账通知")
public class YzfLoanAccrualRabbitMqHandler extends AbsRabbitmqHandlerService<LoanAccrualRabbitMqRequest, RabbitMqProcessResponse> {
    public static final String VALIDATE_TIME="2099-01-01 00:00:00";
    @Autowired
    private CommonService commonService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public void verifyParameter(LoanAccrualRabbitMqRequest request) throws BizException {
    }

    @Override
    public RabbitMqProcessResponse handle(LoanAccrualRabbitMqRequest request) throws ServiceException {
        logger.info("翼支付额度变更消息:{}", JSONObject.toJSONString(request));
        //查询授信信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(request.getUid()
                , request.getChannel());
        if (!RespChannelCoreCode.STATUS_S.getCode().equals(queryCreditResponse.getResult())) {
            logger.info("三方进件号:{} 状态不是审核通过，非法!忽略", new Object[]{queryCreditResponse.getApplyNo()});
            throw new BizException("非法的状态!");
        }
        ;
        UserApply applyLocalData = userApplyWrapMapper.getUserApply(request.getUid(), request.getChannel());
        if (queryCreditResponse.getLimit().intValue() !=
                applyLocalData.getCreditLimit().intValue()) {
            UserApply userApply = new UserApply();
            userApply.setId(queryCreditResponse.getUserApplyPrimaryId());
            userApply.setCreditLimit(queryCreditResponse.getLimit());
            userApply.setAssetLimit(queryCreditResponse.getLimit());
            userApplyWrapMapper.updateByPrimaryKeySelective(userApply);
        }
        ;

        List<YzfLimitChangeNotifyBo.RateInfo> rateList = new ArrayList<>();
        YzfLimitChangeNotifyBo.RateInfo rateInfo = new YzfLimitChangeNotifyBo.RateInfo();
        rateInfo.setRateUnit("1");
        rateInfo.setRate(String.format("%.2f", queryCreditResponse.getLoanRate().get(0)));
        rateInfo.setPeriod("9999");
        rateList.add(rateInfo);
        YzfLimitChangeNotifyBo notify = YzfLimitChangeNotifyBo.builder()
                .applyNo(queryCreditResponse.getApplyNo())
                .updateLimit(queryCreditResponse.getMaxAmount())
                .effectiveDate(DateUtil.convert2Str(new Date(), DateUtil.STANDARD_DATE_TIME_FORMAT))
                .changeType(request.getLimitChangeType() == LimitChangeEnum.UP ? "01" : "02")
                .expiryDate(Objects.nonNull(queryCreditResponse.getExpiryTime()) ? DateUtil.convert2Str(queryCreditResponse.getExpiryTime(),DateUtil.STANDARD_DATE_TIME_FORMAT) : null)
                .rateList(rateList)
                .build();

        //调额通知第三方
        logger.info("开始调用翼支付额度变更推送：{}", JSON.toJSONString(notify));
        YzfNotifOutDTO outDto = commonService.
                egressPost(request.getChannel(), "availableQuotaChangeNotify", notify, YzfNotifOutDTO.class);
        logger.info("翼支付额度变更推送响应：{}", JSON.toJSONString(outDto));
        if (outDto.getSuccess() != true) {
            logger.warn("额度变更返回结果非成功! 结果:" + outDto.getSuccess() + ";内容:" + outDto.getResult());
            throw new ServiceException(new RuntimeException(outDto.getErrorMsg()));
        }
        ;
        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }

}

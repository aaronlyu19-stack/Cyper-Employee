package cn.caijiajia.channelcore.difference.zhx.service;

import static cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant.ROUTENAME_CODE_VIVO;
import javax.annotation.Resource;
import cn.caijiajia.channelcore.difference.zhx.constants.ZhxCreditStatusEnum;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson.JSON;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.entity.mqdto.ZhxNotifOutDto;
import cn.caijiajia.channelcore.difference.zhx.entity.mqdto.notify.ZhxCreditResultPushNotifyBody;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.difference.credit.ICreditApplyNotifyService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import lombok.extern.slf4j.Slf4j;
import java.util.Date;

@Slf4j
@Service
public class ZhxCreditApplyServiceImpl implements ICreditApplyNotifyService {

    @Resource
    private CommonService commonService;

    @Override
    public String channel() {
        return ROUTENAME_CODE_VIVO;
    }

    @Override
    public void notify(String result, UserApiAccountOutBo userApiAccount, UserApply userApply,
                       UserApplyLog userApplylog) {
        log.info("收到授信结果参数通知RD,result:{},userApiAccount:{},userApply:{},userApplylog:{}", result, JSON.toJSONString(userApiAccount), JSON.toJSONString(userApply), JSON.toJSONString(userApplylog));
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(result), () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApply != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApplylog != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        ZhxCreditResultPushNotifyBody notifyBody = new ZhxCreditResultPushNotifyBody();
        notifyBody.setSerial(userApply.getSerial());
        notifyBody.setUid(userApply.getCuid());
        notifyBody.setChannel(userApply.getChannel());
        if (CreditStatusEnum.ACCEPTED.name().equals(result)) {
            notifyBody.setResult(ZhxCreditStatusEnum.FUND_ACCEPTED.name());
        }
        if (CreditStatusEnum.DENIED.name().equals(result)) {
            notifyBody.setResult(ZhxCreditStatusEnum.FUND_DENIED.name());
            Date date = new Date();
            notifyBody.setApprovalTime(date.getTime());
        }
        //通知第三方
        ZhxNotifOutDto notifOut = commonService.egressPost(ZhxSystemConstant.ROUTENAME_CODE_VIVO,
                "creditResultNotify", notifyBody, ZhxNotifOutDto.class);
        String bizContent = notifOut.getBizContent();
        if (StringUtils.isBlank(bizContent)) {
            log.warn(" 通知融担前置授信结果返回数据异常 creditResultNotify , 请检查相关参数");
            throw new ServiceException(new RuntimeException("通知融担前置授信结果返回数据异常"));
        }
        String rdResult = JSON.parseObject(bizContent).getString("result");
        String rdReasonMsg = JSON.parseObject(bizContent).getString("reasonMsg");
        if ("S".equals(rdResult)) {
            log.info("通知融担前置借款结果消息已发送--融担前置返回正常");
        }else{
            if (StringUtils.isBlank(rdReasonMsg)) rdReasonMsg = "未知异常";
            throw new ServiceException(new RuntimeException(rdReasonMsg));
        }
    }
}

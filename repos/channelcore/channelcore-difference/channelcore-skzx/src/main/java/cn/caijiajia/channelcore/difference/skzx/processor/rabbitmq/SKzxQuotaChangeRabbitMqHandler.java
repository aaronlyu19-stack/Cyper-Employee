package cn.caijiajia.channelcore.difference.skzx.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.constants.credit.CreditResult;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditResponse;
import cn.caijiajia.channelcore.difference.skzx.mapstruct.CreditQueryMapping;
import cn.caijiajia.channelcore.difference.skzx.service.credit.SkzxQueryCreditService;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.AdjustLimitList;
import cn.caijiajia.channelcore.entity.mqdto.AdjustPriceList;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * 360数科智信调额通知
 *
 * @author wangtaotao
 */
@RabbitMqHandler(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "channelcore.queue.availableQuota.change", describe = "【消息】360数科智信调额通知")
public class SKzxQuotaChangeRabbitMqHandler extends AbsRabbitmqHandlerService<AvailableQuotaChangeRabbitMqRequest, RabbitMqProcessResponse> {
    @Resource
    private CommonService commonService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private SkzxQueryCreditService queryCreditService;

    @Override
    public void verifyParameter(AvailableQuotaChangeRabbitMqRequest request)
            throws BizException {
    }

    @Override
    public RabbitMqProcessResponse handle(AvailableQuotaChangeRabbitMqRequest request)
            throws ServiceException {
        logger.info("360数科智信调额消息:{}", JSONObject.toJSON(request));
        UserApply applyLocalData = userApplyWrapMapper.getUserApply(request.getUid(), request.getChannel());
        //查询授信信息
        QueryCreditRequest qcr = new QueryCreditRequest();
        qcr.setUserId(applyLocalData.getCuid());
        qcr.setApplyNo(applyLocalData.getSerial());
        final SkzxQueryCreditResponse queryCreditResponse = queryCreditService.handle(qcr);
        final String applyNo = queryCreditResponse.getCreditApplyNo();
        if (!CreditResult.S.name().equals(queryCreditResponse.getStatus())) {
            logger.info("三方进件号:{} 状态不是审核通过，非法!忽略", applyNo);
            throw new BizException("非法的状态!");
        }
        AdjustLimitList adjustLimit = request.getAdjustLimitList();
        AdjustPriceList adjustPrice = request.getAdjustPriceList();
        UserApply userApply = new UserApply();
        userApply.setId(applyLocalData.getId());
        if (adjustLimit != null) {
            if (applyLocalData.getCreditLimit() == null || queryCreditResponse.getCreditInfo().getCreditAmt() == null) {
                logger.info("三方进件号:{} 调额数据为空，非法!忽略", applyNo);
                throw new BizException("非法的数据!");
            }
            // 更新本地额度
            userApply.setCreditLimit(Integer.parseInt(queryCreditResponse.getCreditInfo().getCreditAmt()) * 100);
            userApply.setAssetLimit(Integer.parseInt(queryCreditResponse.getCreditInfo().getCreditAmt()) * 100);
        }
        userApply.setAssetAccountExpireDate(Optional.ofNullable(queryCreditResponse.getCreditInfo().getEndDate())
                .map(date -> DateUtil.fromStr(date, DateUtil.SECOND_DATE_FORMAT))
                .orElse(DateUtil.defaultValidDate()));
        userApplyWrapMapper.updateByPrimaryKeySelective(userApply);
        if (adjustPrice != null) {
            //如果是调价，重新赋值调价后的利率
            if (adjustPrice.getPreFeeValue() == null || CollectionUtils.isEmpty(queryCreditResponse.getProductInfoList())) {
                logger.info("三方进件号:{} 调价数据为空，非法!忽略", applyNo);
                throw new BizException("非法的数据!");
            }
        }
        //调额通知第三方
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(SkzxConstants.BIZ_REQUEST_METHOD, "changeCreditProduct");
        commonService.egressPost(SystemChannel.SKZX.getChannel(), "availableQuotaChangeNotify", CreditQueryMapping.INSTANCE.toChangeCreditProductNotifyReq(queryCreditResponse), null, null);
        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }


}

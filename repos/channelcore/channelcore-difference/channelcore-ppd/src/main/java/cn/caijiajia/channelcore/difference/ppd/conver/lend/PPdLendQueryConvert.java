package cn.caijiajia.channelcore.difference.ppd.conver.lend;

import java.text.ParseException;
import java.util.Date;

import javax.annotation.Resource;

import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;

import com.alibaba.fastjson.JSON;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.conver.PPdGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendQueryRequest;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend.PPdLendQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;

@HttpHandlerConvertor(routeName = PPdSystemConstant.RouteName_Code, routeKey = "lendQuery")
public class PPdLendQueryConvert extends PPdGroovyHttpConvertor {
    @Resource
    private ICardBasicService cardBasicService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        PPdLendQueryRequest ppdLendQueryRequest = JSON.parseObject(obj.toString(), PPdLendQueryRequest.class);
        ValidateUtil.validate(ppdLendQueryRequest);

        LendQueryRequest lendTrialRequest = convertLendQueryRequest(ppdLendQueryRequest);
        return lendTrialRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof LendQueryResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        PPdLendQueryResponse ppdLendQueryResponse = convertLendQueryResponse((LendQueryResponse) obj);
        return ppdLendQueryResponse;
    }

    private LendQueryRequest convertLendQueryRequest(PPdLendQueryRequest request) {
        //根据orderNo查询用户信息表
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(request.getOrderNo(), HttpReqContextLocal.getChannel());
        if (userApply == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
        }
        LendQueryRequest lendTrialRequest = LendQueryRequest.builder()
                .userId(userApply.getCuid())
                .thirdOrderNo(request.getLoanNo())
                .build();

        return lendTrialRequest;
    }

    private PPdLendQueryResponse convertLendQueryResponse(LendQueryResponse response) {
        LendOrder lendOrder = (LendOrder) HttpReqContextLocal.get().getArguments().get("serviceDataOrder");
        UserApply userApply = userApplyWrapMapper.getUserApplyPass(lendOrder.getUid(), HttpReqContextLocal.getChannel());
        PPdLendQueryResponse pPdLendQueryResponse = PPdLendQueryResponse.builder()
                .orderNo(userApply.getSerial())
                .loanNo(lendOrder.getSerial())
                .assetType(1)
                .loanAmount(lendOrder.getAmount().intValue())
                .loanPeriod(lendOrder.getStage())
                .updateTime(lendOrder.getUpdatedAt().getTime() / 1000)
                .reason(lendOrder.getMessage())
                .canApplyTime(new Date().getTime() / 1000)
                .build();
        LendOrderStatusEnum status = LendOrderStatusEnum.valueOf(lendOrder.getLoanStatus());
        switch (status) {
            case SUBMIT_FAIL: {
                pPdLendQueryResponse.setOrderStatus(169);
                return pPdLendQueryResponse;
            } case LEND_FAIL: {
                pPdLendQueryResponse.setOrderStatus(169);
                return pPdLendQueryResponse;
            } case LEND_SUCCESS: {
            	//// 当前订单整笔逾期 状态转换180
            	Date lastDate = DateUtils.addMonths(lendOrder.getLendDate(), lendOrder.getStage());
            	String currDateStr = DateFormatUtils.ISO_8601_EXTENDED_DATE_FORMAT.format(new Date());
            	Date currDate = null ;
            	try {
            		currDate = DateFormatUtils.ISO_8601_EXTENDED_DATE_FORMAT.parse(currDateStr);
				} catch (ParseException e) {
					logger.warn("格式异常! currDateStr:"+currDateStr, e);
				} ;
				if (currDate != null && lastDate.getTime() >= currDate.getTime()) {
					pPdLendQueryResponse.setOrderStatus(170);
				} else pPdLendQueryResponse.setOrderStatus(180);
                
                return pPdLendQueryResponse;
            } case PAY_OFF: {
                pPdLendQueryResponse.setOrderStatus(200);
                return pPdLendQueryResponse;
            } case PROCESSING: {
                pPdLendQueryResponse.setOrderStatus(160);
                return pPdLendQueryResponse;
            } case CREATED: {
                pPdLendQueryResponse.setOrderStatus(160);
                return pPdLendQueryResponse;
            } default:
                pPdLendQueryResponse.setOrderStatus(90);
                return pPdLendQueryResponse;
        }

    }
    
}

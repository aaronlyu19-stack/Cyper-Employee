package cn.caijiajia.channelcore.difference.tckj.conver.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tckj.constants.http.BusiTypeEnum;
import cn.caijiajia.channelcore.difference.tckj.constants.http.LendStatusEnum;
import cn.caijiajia.channelcore.difference.tckj.constants.http.LoanUsageEnum;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend.TckjLendSubmitRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend.TckjLendSubmitResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.Validator;

/**
 * @author wuxiaoxing
 * @date 2022/10/27 15:04
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "lendSubmit")
public class TckjLendSubmitConvert extends TckjGroovyHttpConvertor {

    /**
     * 外部订单号
     */
    private static final String THIRD_ORDER_NO = "thirdOrderNo";

    @Autowired
    private ConfigsUtil configsUtil;

    @Autowired
    private IUserService userService;

    @Autowired
    private Validator validator;

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Autowired
    private LendBasicServiceImpl lendBasicService;
    @Autowired
    private ApiLendPurposeDictService apiLendPurposeDictService;

    @Override
    public Request convertorToRequest(Object obj) {
        TckjLendSubmitRequest tckjLendSubmitRequest = JSON.parseObject(obj.toString(), TckjLendSubmitRequest.class);
        ValidateUtil.validate(validator, tckjLendSubmitRequest);
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        UserApply ua = userApplyWrapMapper.getUserApplyPassByCuid(tckjLendSubmitRequest.getOpenId(), channel);
        if (ua == null) {
            throw new BizException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg());
        }
        UserInfo userInfo = userService.queryByCuidAndChannel(tckjLendSubmitRequest.getOpenId(), channel);

        LendSubmitRequest lendSubmitRequest = new LendSubmitRequest();
        lendSubmitRequest.setUserId(ua.getCuid());
        lendSubmitRequest.setThirdOrderNo(tckjLendSubmitRequest.getOrderId().toString());
        lendSubmitRequest.setProductId(channelParam.getString("productId"));
        lendSubmitRequest.setAmount(tckjLendSubmitRequest.getAmount());
        lendSubmitRequest.setStage(tckjLendSubmitRequest.getTerm());
        lendSubmitRequest.setTermUnit(2);
        lendSubmitRequest.setLoanPurpose(
                apiLendPurposeDictService.apiLendPurpose(SystemConstant.TCKJ_ROUTENAME,
                        StringUtils.isBlank(tckjLendSubmitRequest.getLoanUsage()) ?
                                LoanUsageEnum.CODE_0.getCode() : tckjLendSubmitRequest.getLoanUsage(),
                        StringUtils.isBlank(tckjLendSubmitRequest.getLoanUsage()) ?
                                LoanUsageEnum.CODE_0.getDesc() : LoanUsageEnum.valueOf("CODE_" + tckjLendSubmitRequest.getLoanUsage()).getDesc()));
        lendSubmitRequest.setBankCard(tckjLendSubmitRequest.getBankCard());
        lendSubmitRequest.setNeedVcode(true);
        lendSubmitRequest.setName(userInfo.getName());
        lendSubmitRequest.setMobile(userInfo.getMobile());
        String extendInfo = tckjLendSubmitRequest.getExtendInfo();
        // 新增地域限制扩展参数
        if (StringUtils.isNotBlank(extendInfo)) {
            JSONObject ext = JSONObject.parseObject(extendInfo);
            if (ext != null) {
                String bankArea = ext.getString("bankArea");
                lendSubmitRequest.setBankArea(bankArea);
            }
        }
        HttpReqContextLocal.getArgs().put(THIRD_ORDER_NO, lendSubmitRequest.getThirdOrderNo());
        return lendSubmitRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        return TckjLendSubmitResponse.builder()
                .status(LendStatusEnum.PROCESSING.getCode())
                .build();
    }


    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (HttpReqContextLocal.getArgs().containsKey(THIRD_ORDER_NO)) {
            String thirdOrderNo = (String) HttpReqContextLocal.getArgs().get(THIRD_ORDER_NO);
            LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(thirdOrderNo, SystemConstant.TCKJ_ROUTENAME);
            if (lendOrder != null) {
                if (LendOrderStatusEnum.isLendSuc(lendOrder.getLoanStatus())) {
                    return TckjLendSubmitResponse.builder()
                            .status(LendStatusEnum.SUCCESS.getCode())
                            .build();
                }
                if (LendOrderStatusEnum.isLendProcessing(lendOrder.getLoanStatus())) {
                    return TckjLendSubmitResponse.builder()
                            .status(LendStatusEnum.PROCESSING.getCode())
                            .build();
                }
            }
        }

        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.BIND_CARD_NO_IMMEDIATELY_SMS.getCode().equals(se.getErrorCode())) {
                return TckjLendSubmitResponse.builder()
                        .status(3)
                        .desc(se.getErrorMessage())
                        .busiType(BusiTypeEnum.SMS.getCode())
                        .build();
            } else {
                return TckjLendSubmitResponse.builder()
                        .status(1)
                        .desc(se.getErrorMessage())
                        .build();
            }
        }
        return TckjLendSubmitResponse.builder()
                .status(1)
                .desc(throwable.getMessage())
                .build();
    }

}

package cn.caijiajia.channelcore.difference.skzx.conver.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.LoanPurposeEnum;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.ReasonCodeEnum;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.ResultStatusEnum;
import cn.caijiajia.channelcore.difference.skzx.conver.SkzxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.skzx.entity.notify.SkzxQficoApplyResponse;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.SkzxLendSubmitRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.SkzxLendSubmitResponse;
import cn.caijiajia.channelcore.difference.skzx.service.credit.SkzxQficoService;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.channelcore.difference.skzx.constants.SkzxEquityConstants.CHECK_MODEL_OB;
import static cn.caijiajia.channelcore.difference.skzx.constants.SkzxEquityConstants.CHECK_MODEL_OP;

/**
 * @author wuxiaoxing
 * @date 2022/10/27 15:04
 */
@HttpHandlerConvertor(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "lendSubmit")
public class SkzxLendSubmitConvert extends SkzxGroovyHttpConvertor {

    @Autowired
    private ConfigsUtil configsUtil;

    @Autowired
    private IUserService userService;

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private ApiLendPurposeDictService apiLendPurposeDictService;
    @Autowired
    private SkzxQficoService qficoService;

    @Override
    public Request convertorToRequest(Object obj) {
        SkzxLendSubmitRequest skzxLendSubmitRequest = JSON.parseObject(obj.toString(), SkzxLendSubmitRequest.class);
        skzxLendSubmitRequest.setIdCardOcrInfo(null);
        HttpReqContextLocal.get().getArguments().put("skzxLendSubmitRequest", skzxLendSubmitRequest);
        ValidateUtil.validate(skzxLendSubmitRequest);
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        UserApply ua = userApplyWrapMapper.getUserApplyPassByCuid(skzxLendSubmitRequest.getUserId(), channel);
        if (ua == null) {
            throw new BizException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg());
        }
        UserInfo userInfo = userService.queryByCuidAndChannel(skzxLendSubmitRequest.getUserId(), channel);

        LendSubmitRequest lendSubmitRequest = new LendSubmitRequest();
        lendSubmitRequest.setUserId(ua.getCuid());
        lendSubmitRequest.setThirdOrderNo(skzxLendSubmitRequest.getLoanApplyNo());
        lendSubmitRequest.setProductId(channelParam.getString("productId"));
        lendSubmitRequest.setAmount(NumberUtil.yuan2Fen(skzxLendSubmitRequest.getLoanAmt()));
        lendSubmitRequest.setStage(Integer.parseInt(skzxLendSubmitRequest.getTerm()));
        lendSubmitRequest.setTermUnit(2);
        lendSubmitRequest.setLoanPurpose(
                apiLendPurposeDictService.apiLendPurpose(SystemConstant.SKZX_ROUTENAME,
                        skzxLendSubmitRequest.getLoanPurpose(),
                        LoanPurposeEnum.valueOf("CODE_" + skzxLendSubmitRequest.getLoanPurpose()).getDesc()));
        lendSubmitRequest.setBankCard(skzxLendSubmitRequest.getBankCardInfo().getBankCardNo());
        lendSubmitRequest.setName(userInfo.getName());
        lendSubmitRequest.setMobile(userInfo.getMobile());
        // 申请查询信用分
        final JSONObject extInfo = JSON.parseObject(JSON.toJSONString(skzxLendSubmitRequest));
        String qficoApplyNo = UuidUtil.randomUUID();
        extInfo.put(SkzxConstants.API_APPEN_AUDIT_SKZX_QFICO_LEND_APPLY_NO, qficoApplyNo);
        final SkzxQficoApplyResponse skzxQficoApplyResponse = qficoService.qficoLendApply(qficoApplyNo, skzxLendSubmitRequest.getLoanApplyNo(), skzxLendSubmitRequest.getBankCardInfo());
        extInfo.put(SkzxConstants.API_APPEN_AUDIT_SKZX_QFICO_LEND_APPLY_RESULT, Optional.ofNullable(skzxQficoApplyResponse).map(SkzxQficoApplyResponse::getAssessResult).orElse(null));
        lendSubmitRequest.setExtInfo(extInfo.toJSONString());
        // 是否可以走权益
        setChooseEquityLend(skzxLendSubmitRequest.getCheckModel(), lendSubmitRequest);
        return lendSubmitRequest;
    }

    private void setChooseEquityLend(String checkModel, LendSubmitRequest lendSubmitRequest) {
        if (Objects.equals(checkModel, CHECK_MODEL_OB)) {
            lendSubmitRequest.setChooseEquityLend(Indicator.Y);
            lendSubmitRequest.setChannelEquityOrderNo(UuidUtil.uuid());
            return;
        }
        if (Objects.equals(checkModel, CHECK_MODEL_OP)) {
            lendSubmitRequest.setChooseEquityLend(Indicator.N);
        }
    }

    @Override
    public Response convertToDto(Object obj) {
        SkzxLendSubmitRequest skzxLendSubmitRequest = (SkzxLendSubmitRequest) HttpReqContextLocal.getArgs().get("skzxLendSubmitRequest");
        return SkzxLendSubmitResponse.builder()
                .userId(skzxLendSubmitRequest.getUserId())
                .loanApplyNo(skzxLendSubmitRequest.getLoanApplyNo())
                .partnerLoanNo(skzxLendSubmitRequest.getLoanApplyNo())
                .applyResult(ResultStatusEnum.SUCCESS.getCode())
                .loanStatus(ResultStatusEnum.PROCESSING.getCode())
                .build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        SkzxLendSubmitRequest skzxLendSubmitRequest = (SkzxLendSubmitRequest) HttpReqContextLocal.getArgs().get("skzxLendSubmitRequest");
        return SkzxLendSubmitResponse.builder()
                .userId(skzxLendSubmitRequest.getUserId())
                .loanApplyNo(skzxLendSubmitRequest.getLoanApplyNo())
                .partnerLoanNo(skzxLendSubmitRequest.getLoanApplyNo())
                .applyResult(ResultStatusEnum.FAIL.getCode())
                .loanStatus(ResultStatusEnum.FAIL.getCode())
                .reasonCode(ReasonCodeEnum.FAIL.getCode())
                .reasonMsg(throwable.getMessage())
                .build();
    }

}

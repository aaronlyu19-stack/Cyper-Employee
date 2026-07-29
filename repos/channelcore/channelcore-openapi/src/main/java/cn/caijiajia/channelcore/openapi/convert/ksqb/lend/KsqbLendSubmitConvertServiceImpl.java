package cn.caijiajia.channelcore.openapi.convert.ksqb.lend;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbCreaditMode;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbLoanApplyState;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbRespCode;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbResponse;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbLendSubmitResponse;
import cn.caijiajia.channelcore.openapi.service.CommonChannelService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;


/**
 * 快手借款提交转换
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
@Slf4j
public class KsqbLendSubmitConvertServiceImpl implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.LEND_SUBMIT;
    }

    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Autowired
    private CommonChannelService commonChannelService;

    /**
     * 将请求对象转换为具体的请求格式。
     *
     * @param req 原始请求对象，需要进行转换和填充。
     * @param requestBody 提供额外请求数据的载体，用于提取特定的信息进行处理。
     * @return 转换后的请求对象，准备进行进一步的处理或发送。
     */
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        // 将请求体强转为LendSubmitRequest类型，以便提取特定字段
        LendSubmitRequest lendSubmitRequest = (LendSubmitRequest) requestBody;
        // 根据授信类型进行参数校验
        checkAccoundingToCreditType(lendSubmitRequest);
        // 清空特定字段的值，为后续逻辑做准备
        JSONObject jsonObject = JSON.parseObject(req.toString());
        JSONPath.set(jsonObject,"$.data.basic_info.id_card_front_pic_base64","");
        JSONPath.set(jsonObject,"$.data.basic_info.id_card_back_pic_base64","");
        JSONPath.set(jsonObject,"$.data.face_verify_info.face_pic_base64","");
        // 记录原始请求内容
        lendSubmitRequest.setOriginRequest(jsonObject.toString());
        // 检查证书号码是否为空，如果为空则尝试从用户申请信息中获取
        if(StringUtils.isBlank(lendSubmitRequest.getCertificateNo())){
            // 根据申请编号和路由名称获取用户申请信息
            UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(lendSubmitRequest.getApplyNo(), channel());
            if(Objects.nonNull(userApply)){
                // 根据用户ID、路由名称和银行卡号查询绑定的银行卡信息
                BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNo(userApply.getCuid(), channel(), lendSubmitRequest.getBankCard());
                if(Objects.nonNull(bindCard)){
                    // 如果查询到绑定的银行卡信息，则将身份证号码设置到请求体中
                    lendSubmitRequest.setCertificateNo(bindCard.getIdNo());
                }
            }
        }
        // 返回转换和填充后的请求对象
        return lendSubmitRequest;
    }

    private void checkAccoundingToCreditType(LendSubmitRequest lendSubmitRequest) {
        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(lendSubmitRequest.getApplyNo(), channel());
        PreconditionUtil.checkArgument(userApplyLog != null, () -> new ParamCheckException("credit Illegal"));
        String applyInfoStr = userApplyLog.getApplyInfo();
        KsqbCreaditMode ksqbCreaditMode = Optional.ofNullable(applyInfoStr)
                .map(e -> JSON.parseObject(e, CreditApplyRequest.class))
                .map(CreditApplyRequest::getChannelParams)
                .map(channelParams -> channelParams.getObject("creditMode", KsqbCreaditMode.class)).orElse( KsqbCreaditMode.COMPLETE);
        // 保存信息
        Map<String, Object> extendInfo = Optional.ofNullable(lendSubmitRequest.getExtendInfo()).orElse(new HashMap<>());
        extendInfo.put("creditMode", ksqbCreaditMode);
        lendSubmitRequest.setExtendInfo(extendInfo);
        if (ksqbCreaditMode == KsqbCreaditMode.COMPLETE ) {
            return;
        }
        log.info("需要贷中补件信息, applyNo{}", lendSubmitRequest.getApplyNo());

        commonChannelService.checkLendSubmitEnhanceInfo(lendSubmitRequest);




    }



    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        LendSubmitRequest lendSubmitRequest = (LendSubmitRequest) request;
        JSONPath.set(resp, "$.data.institution_loan_apply_no", lendSubmitRequest.getThirdOrderNo());
        return resp;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        LendSubmitRequest lendSubmitRequest = (LendSubmitRequest) request;
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            String errorCode = ex.getErrorCode();
            if (ChannelBusinessErrorEnum.BIND_CARD_NEED_SIGN.getCode().equals(errorCode)) {
                String seqNo = (String) HttpReqContextLocal.get().getArguments().get("seqNo");
                return KsqbResponse.builder()
                        .data(KsqbLendSubmitResponse.builder()
                                .code(KsqbRespCode.NEED_VERIFY_INSTITUTION_SMS.name())
                                .msg(KsqbRespCode.NEED_VERIFY_INSTITUTION_SMS.getDesc())
                                .institutionLoanApplyNo(lendSubmitRequest.getThirdOrderNo())
                                .loanApplyState(KsqbLoanApplyState.FAIL.name())
                                .loanApplyResultRemark(KsqbRespCode.NEED_VERIFY_INSTITUTION_SMS.getDesc())
                                .institutionSmsSessionId(seqNo)
                                .build())
                        .build();
            }
        }
        return null;
    }

    @Override
    public String channel() {
        return SystemConstant.KSQB_ROUTENAME;
    }
}

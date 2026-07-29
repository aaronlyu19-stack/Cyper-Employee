package cn.caijiajia.channelcore.openapi.convert.dxm.credit;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.constants.enums.RiskAccountStatus;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.convert.dxm.DxmBaseConvertService;
import cn.caijiajia.channelcore.service.common.user.UserInfoHelper;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * <pre>
 * 度小满用户进件结果查询
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Slf4j
@Service
public class DxmCreditLimitConvertServiceImpl extends DxmBaseConvertService implements IConvertService {

    @Autowired
    private ConfigsUtil configsUtil;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private BlockCodeFeignClient blockCodeFeignClient;

    @Autowired
    private UserInfoHelper userInfoHelper;

    @Override
    public String scene() {
        return RouteKey.CREDIT_LIMIT;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        CreditLimitResponse creditLimitResponse = (CreditLimitResponse) responseBody;
        // 切换到新流程查询额度信息
        final boolean creditLimitQuerySwitchV2 = configsUtil.commonInGray(CommonGraySwitch.CREDIT_LIMIT_QUERY_SWITCH_V2, this.channel(), creditLimitResponse.getUid());
        if (creditLimitQuerySwitchV2) {
            return this.convertToDtoNew(creditLimitResponse, resp);
        }

        //支持的期数
        final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.DXM_ROUTENAME);
        final List<Integer> stageList = channelConfig.getLendConfig().getStageList();
        List<JSONObject> list = (List<JSONObject>) JSONPath.read(JSON.toJSONString(resp), "$.data.bizMsg.priceInfo");
        List<JSONObject> collect = list.stream()
                .filter(e -> stageList.contains(Integer.valueOf(JSONPath.read(JSON.toJSONString(e), "$.supportPeriods").toString())))
                .collect(Collectors.toList());
        JSONPath.set(resp,"$.data.bizMsg.priceInfo",collect);

        UserVo userVo = userFeignClient.getUserInfo(creditLimitResponse.getUid());
        if (Objects.nonNull(userVo) && userInfoHelper.isUserCancelled(userVo)) {
            JSONPath.set(resp, "$.data.bizMsg.status", 2);
        }

        final BigDecimal creditAmount = ObjectUtils.defaultIfNull(creditLimitResponse.getCreditAmount(), BigDecimal.ZERO);
        final BigDecimal usedAmount = ObjectUtils.defaultIfNull(creditLimitResponse.getUsedAmount(), BigDecimal.ZERO);
        BigDecimal availableAmount = ObjectUtils.defaultIfNull(creditLimitResponse.getAvailableAmount(), BigDecimal.ZERO);

        // 判断用户管制
        List<BlockCodeQueryResp> blockCodeQueryRespList = blockCodeFeignClient.listBlockCodes(creditLimitResponse.getUid(), null, null);
        if (CollectionUtils.isNotEmpty(blockCodeQueryRespList)) {
            availableAmount = BigDecimal.ZERO;
            JSONPath.set(resp, "$.data.bizMsg.availableLimit", 0);
        }

        // 判断用户冻结
        this.calculateLockedAmount(creditLimitResponse, availableAmount, resp, creditAmount, usedAmount);

        return resp;
    }

    /**
     * 新流程查询额度信息
     *
     * @param creditLimitResponse 额度查询返回结果
     * @param resp                返回结果
     * @return 返回结果
     */
    public Object convertToDtoNew(CreditLimitResponse creditLimitResponse, Object resp) {
        // 注销
        if (Indicator.Y.name().equals(creditLimitResponse.getClosed())) {
            JSONPath.set(resp, "$.data.bizMsg.status", 2);
        }

        final BigDecimal creditAmount = ObjectUtils.defaultIfNull(creditLimitResponse.getCreditAmount(), BigDecimal.ZERO);
        final BigDecimal usedAmount = ObjectUtils.defaultIfNull(creditLimitResponse.getUsedAmount(), BigDecimal.ZERO);
        BigDecimal availableAmount = ObjectUtils.defaultIfNull(creditLimitResponse.getAvailableAmount(), BigDecimal.ZERO);

        // 判断用户管制
        if (Indicator.Y.name().equals(creditLimitResponse.getBlocked())) {
            availableAmount = BigDecimal.ZERO;
            JSONPath.set(resp, "$.data.bizMsg.availableLimit", 0);
        }
        this.calculateLockedAmount(creditLimitResponse, availableAmount, resp, creditAmount, usedAmount);
        return resp;
    }

    /**
     * 计算锁定额度: 锁定额度=度小满授信额度-度小满已用额度-度小满可用额度
     *
     * @param creditLimitResponse 额度查询返回结果
     * @param availableAmount     可用额度
     * @param resp                返回结果
     * @param creditAmount        授信额度
     * @param usedAmount          已用额度
     */
    private void calculateLockedAmount(CreditLimitResponse creditLimitResponse, BigDecimal availableAmount, Object resp, BigDecimal creditAmount, BigDecimal usedAmount) {
        // 判断用户冻结
        final String accountStatus = creditLimitResponse.getAccountStatus();
        if (RiskAccountStatus.FROZEN.name().equals(accountStatus)) {
            availableAmount = BigDecimal.ZERO;
            JSONPath.set(resp, "$.data.bizMsg.availableLimit", 0);
        }
        // 计算锁定额度: 锁定额度=度小满授信额度-度小满已用额度-度小满可用额度
        BigDecimal lockedAmount = creditAmount.subtract(usedAmount).subtract(availableAmount);
        if (lockedAmount.compareTo(BigDecimal.ZERO) < 0) {
            log.warn("锁定额度计算错误,度小满授信额度:" + creditAmount + ",度小满已用额度:" + usedAmount + ",度小满可用额度:" + availableAmount);
            lockedAmount = BigDecimal.ZERO;
        }
        JSONPath.set(resp, "$.data.bizMsg.lockedLimit", NumberUtil.yuan2Fen(lockedAmount));
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        DxmResCode resCode = DxmResCode.WRONG_ERROR;
        String errorCode;
        String errorMessage = throwable.getMessage();
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            errorCode = ex.getErrorCode();
            errorMessage = ex.getErrorMessage();
            if (ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode().equals(errorCode)) {
                resCode = DxmResCode.APPLY_NO_NOT_EXIST_ERROR;
            }
            if (ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode().equals(errorCode) || ChannelBusinessErrorEnum.ACCOUNT_NOT_EXIST.getCode().equals(errorCode)) {
                resCode = DxmResCode.ACCOUNT_STATE_ERROR;
            }
            if(ChannelBusinessErrorEnum.ACCOUNT_CLOSED.getCode().equals(errorCode) ){
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("status",2);
                return super.success(jsonObject);
            }
        }
        if (throwable instanceof ParamCheckException) {
            resCode = DxmResCode.ARG_ERROR;
            errorMessage = StringUtils.replace(errorMessage, "必填！", "");
        }
        return super.error(resCode,errorMessage);
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }
}

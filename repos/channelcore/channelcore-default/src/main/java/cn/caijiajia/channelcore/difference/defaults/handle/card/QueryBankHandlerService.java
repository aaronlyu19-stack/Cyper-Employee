package cn.caijiajia.channelcore.difference.defaults.handle.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.entity.config.BankConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryBankRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryBankResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryBankResponse.BankResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.paymentengine.BankDataFeignDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.paymentengine.common.response.BankInfoQueryResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * <pre>
 * 查询银行列表
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@RestFulHandler(name = "queryBank", describe = "【接口】查询银行列表接口")
public class QueryBankHandlerService extends AbsRestFulHandlerService<QueryBankRequest, DefaultResponseBody> {

    /**
     * 渠道支持银行列表
     */
    private static final String SUPPORT_BANK_LIST = "supportBankList";

    @Autowired
    private ConfigsUtil configsUtil;

    @Autowired
    private BankDataFeignDelegator bankDataFeignDelegator;

    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;

    @Override
    public void verifyParameter(QueryBankRequest request) throws BizException {
    }

    @Override
    public DefaultResponseBody handle(QueryBankRequest queryCardRequest) throws ServiceException {
        String channel = ParameterThreadLocal.getRequestChannel();

        // 渠道支持银行
        List<String> supportBankList = Lists.newArrayList();
        final JSONObject channelParam = configsUtil.getChannelParam(channel);
        if (channelParam.containsKey(SUPPORT_BANK_LIST)) {
            supportBankList = channelParam.getJSONArray(SUPPORT_BANK_LIST).toJavaList(String.class);
        }

        // 查询支持的银行卡v2
        boolean queryBankV2 = configsUtil.commonInGray(CommonGraySwitch.QUERY_BANK_V2, channel, null);
        if(BooleanUtils.isTrue(queryBankV2)){
            return queryBankResponse(queryCardRequest,channel,supportBankList);
        }

        BankConfig bankConfig = configsUtil.fetchBankConfig();
        Map<String, String> banks = bankConfig.getBanks();
        QueryBankResponse queryBankResponse = new QueryBankResponse();
        if (banks != null && !banks.isEmpty()) {
            List<BankResponse> bankResponses = Lists.newArrayList();
            for (Map.Entry<String, String> entry : banks.entrySet()) {
                final String bankNo = entry.getKey();
                final String bankName = entry.getValue();
                if (CollectionUtils.isEmpty(supportBankList) || supportBankList.contains(bankNo)) {
                    bankResponses.add(BankResponse.builder()
                            .bankNo(bankNo)
                            .bankName(bankName)
                            .build());
                }
            }
            queryBankResponse.setBankList(bankResponses);
        }
        queryBankResponse.setUserId(queryCardRequest.getUserId());
        return queryBankResponse;
    }

    /**
     * 查询支持的银行卡v2
     * @param queryCardRequest
     * @param channel
     * @param supportBankList
     * @return
     */
    private QueryBankResponse queryBankResponse(QueryBankRequest queryCardRequest,String channel,List<String> supportBankList){
        QueryBankResponse queryBankResponse = new QueryBankResponse();
        List<BankResponse> bankResponses = Lists.newArrayList();

        String assetBank=null;
        String assetId = null;
        //查询当日最近一次查询
        LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelTodayLatest(queryCardRequest.getUserId(), channel);
        if(Objects.nonNull(lendTrailLog)){
            assetBank = lendTrailLog.getBank();
            assetId = lendTrailLog.getAssetId();
        }

        //调用paymentengine查询支持的银行卡
        List<BankInfoQueryResp> bankList = bankDataFeignDelegator.getBankList(assetBank,assetId);
        if(CollectionUtils.isNotEmpty(bankList)){
            bankList.forEach(bankInfoQueryResp -> {
                String bankCode = configsUtil.getBankCode(bankInfoQueryResp.getBankShortCode());
                if(StringUtils.isNotBlank(bankCode) && (CollectionUtils.isEmpty(supportBankList) || supportBankList.contains(bankCode))){
                    bankResponses.add(BankResponse.builder()
                            .bankNo(bankCode)
                            .bankName(bankInfoQueryResp.getBankShortName())
                            .build());
                }
            });
        }
        queryBankResponse.setBankList(bankResponses);
        queryBankResponse.setUserId(queryCardRequest.getUserId());
        return queryBankResponse;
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

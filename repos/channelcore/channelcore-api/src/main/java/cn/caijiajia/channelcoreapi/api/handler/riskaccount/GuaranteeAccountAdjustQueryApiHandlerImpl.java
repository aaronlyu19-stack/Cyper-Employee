package cn.caijiajia.channelcoreapi.api.handler.riskaccount;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.AccountAdjustQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.AccountAdjustQueryResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.AccountAdjustQueryResp.AccountAdjustDetail;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.RiskAccountMapping;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountOperationService;
import cn.caijiajia.channelcoreapi.util.CollectionUtil;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 融担额度调价结果查询
 *
 * @author wangtaotao
 * @date 2025/10/01 16:37
 */
@Service
public class GuaranteeAccountAdjustQueryApiHandlerImpl implements IApiHandler<AccountAdjustQueryReq, AccountAdjustQueryResp> {

    @Autowired
    private RiskAccountOperationService riskAccountOperationService;
    @Autowired
    private CreditQueryService creditQueryService;

    @Override
    public String method() {
        return Method.GUARANTEE_ACCOUNT_ADJUST_QUERY.getMethod();
    }

    @Override
    public AccountAdjustQueryResp handle(AccountAdjustQueryReq accountAdjustApplyReq) {
        final List<String> channelAccountIdList = accountAdjustApplyReq.getChannelAccountIdList();
        final List<CreditApplyRecord> creditApplyRecordList = creditQueryService.findByChannelAndAccount(accountAdjustApplyReq.getChannel(), channelAccountIdList);
        ValidateUtil.checkArgument(CollectionUtils.isNotEmpty(creditApplyRecordList),  ResponseEnum.PARAM_ERROR, "渠道用户Id映射授信记录为空");
        final Map<String, String> creditApplyRecordMap = CollectionUtil.toMap(creditApplyRecordList, CreditApplyRecord::getChannelAccountId, CreditApplyRecord::getRequestSerial);

        List<AccountAdjustDetail> accountAdjustDetailList = Lists.newArrayList();
        for (String channelAccountId : channelAccountIdList) {
            final String channelCreditSerial = CollectionUtil.getOptional(channelAccountId, creditApplyRecordMap).orElseThrow(() -> new ApiBizException(ResponseEnum.PARAM_ERROR, "渠道用户Id映射授信记录不存在"));
            AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
            accountAdjustBO.setBizSerial(accountAdjustApplyReq.getAdjustSerial());
            accountAdjustBO.setChannel(accountAdjustApplyReq.getChannel());
            accountAdjustBO.setChannelCreditSerial(channelCreditSerial);
            riskAccountOperationService.riskAccountAdjustQuery(accountAdjustBO);
            AccountAdjustDetail accountAdjustDetail = RiskAccountMapping.INSTANCE.convertAccountAdjustDetail(accountAdjustBO);
            accountAdjustDetail.setChannelAccountId(channelAccountId);
            accountAdjustDetailList.add(accountAdjustDetail);
        }
        return RespUtil.createSuccessResp(new AccountAdjustQueryResp()
                .setAdjustSerial(accountAdjustApplyReq.getAdjustSerial())
                .setAccountAdjustDetailList(accountAdjustDetailList)
        );
    }

    @Override
    public Class<AccountAdjustQueryReq> requestClass() {
        return AccountAdjustQueryReq.class;
    }
}

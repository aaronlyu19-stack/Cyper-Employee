package cn.caijiajia.payment.service.userpay.impl.process.channelrouter;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.BankCardInfoBo;
import cn.caijiajia.payment.domain.bo.common.UserInfoBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayChannelRouterContext;
import cn.caijiajia.payment.domain.bo.signcontract.QuerySignContractInfoInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoOutput;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 参数填充
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USERPAY_CHANNELROUTER_PROCESS_NODE_400101)
public class UserPayChannelRouterBizFlow400101ServiceImpl extends AbstractUserPayBizFlowService {

    @Autowired
    private ISignContractService signContractService;

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Autowired
    private ThreadPoolTaskExecutor emptyReadExecutor;

    @Override
    public ProcessResult process(UserPayChannelRouterContext userPayChannelRouterContext) {

        UserInfoBo userInfo = userPayChannelRouterContext.getUserInfo();
        BankCardInfoBo bankCardInfo = userPayChannelRouterContext.getBankCardInfo();
        // 协议签约成功列表
        List<ThirdPartyChannel> signContractSuccessChannelList = signContractSuccessChanneList(userInfo, bankCardInfo);
        bankCardInfo.setSignContractSuccessChannelListFullParam(signContractSuccessChannelList);

        return createSuccessProcessResult();
    }

    private List<ThirdPartyChannel> signContractSuccessChanneList(UserInfoBo userInfo, BankCardInfoBo bankCardInfo) {

        String uid = userInfo.getUid();
        String cardNo = bankCardInfo.getCardNo();
        QuerySignContractInfoInput querySignContractInfoInput = QuerySignContractInfoInput.builder()
                .uid(uid)
                .cardNo(cardNo)
                .transResultStatusEnum(TransResultStatus.SUCCESS)
                .build();
        List<SignContractInfoOutput> signContractInfoOutputList = signContractService.list(querySignContractInfoInput);
        if (CollectionUtils.isEmpty(signContractInfoOutputList)) {
            return Lists.newArrayList();
        }
        List<ThirdPartyChannel> signContractSuccessChannelList = signContractInfoOutputList.stream()
                .filter(signContractInfoBo -> !StringUtils.isBlank(signContractInfoBo.getContractNo()))
                .map(signContractInfoBo -> Objects.isNull(signContractInfoBo.getThirdPartyChannelEnum()) ? null : ThirdPartyChannel.valueOf(signContractInfoBo.getThirdPartyChannelEnum().name()))
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        return signContractSuccessChannelList;
    }
}

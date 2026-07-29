package cn.caijiajia.channelcore.difference.skzx.service.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditResponse;
import cn.caijiajia.channelcore.difference.skzx.mapstruct.CreditQueryMapping;
import cn.caijiajia.channelcore.difference.skzx.service.credit.SkzxQueryCreditService;
import cn.caijiajia.channelcore.entity.mqdto.BlockCodeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.difference.lend.IBlockCodeService;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 360 管制码
 *
 * @author wuxiaoxing
 * @date 2023/2/6 16:03
 */
@Slf4j
@Service
public class SkzxBlockCodeServiceImpl implements IBlockCodeService {
    @Resource
    private CommonService commonService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private SkzxQueryCreditService queryCreditService;
    @Autowired
    private RiskAccountService riskAccountService;
    @Override
    public String channel() {
        return SystemChannel.SKZX.getChannel();
    }

    @Override
    public void blockCodeNotify(BlockCodeRabbitMqRequest request) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,SystemChannel.SKZX.getChannel());

        UserApply userApply = userApplyWrapMapper.getUserApply(request.getUid(), SystemChannel.SKZX.getChannel());

        if(Objects.isNull(userApply)||!CreditStatusEnum.isAccepted(userApply.getStatus())){
            return;
        }

        QueryCreditRequest qcr = new QueryCreditRequest();
        qcr.setUserId(userApply.getCuid());
        qcr.setApplyNo(userApply.getSerial());
        SkzxQueryCreditResponse skzxQueryCreditResponse = queryCreditService.handle(qcr);

        List<RiskAccountBlockCodeBO> blockCodeBOList = riskAccountService.queryRiskAccountBlockCodeList(request.getUid());

        if ("ADD".equals(request.getOperateType())) {
            if (CollectionUtils.isNotEmpty(blockCodeBOList)) {
                skzxQueryCreditResponse.getCreditInfo().setStatus("TF");
                sendAvailableQuotaChangeNotify(skzxQueryCreditResponse);
            }
        } else {
            if (CollectionUtils.isEmpty(blockCodeBOList)) {
                skzxQueryCreditResponse.getCreditInfo().setStatus("NR");
                sendAvailableQuotaChangeNotify(skzxQueryCreditResponse);
            }
        }
    }

    private void sendAvailableQuotaChangeNotify(SkzxQueryCreditResponse queryCreditResponse) {
        //调额通知第三方
        HttpReqContextLocal.getArgs().put(SkzxConstants.BIZ_REQUEST_METHOD, "changeCreditProduct");
        commonService.egressPost(SystemChannel.SKZX.getChannel(), "availableQuotaChangeNotify", CreditQueryMapping.INSTANCE.toChangeCreditProductNotifyReq(queryCreditResponse), null, null);
    }

}

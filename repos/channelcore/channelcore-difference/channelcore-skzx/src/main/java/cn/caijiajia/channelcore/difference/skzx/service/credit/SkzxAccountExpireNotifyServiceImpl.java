package cn.caijiajia.channelcore.difference.skzx.service.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditResponse;
import cn.caijiajia.channelcore.difference.skzx.mapstruct.CreditQueryMapping;
import cn.caijiajia.channelcore.entity.mqdto.AccountExpireRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.difference.credit.IAccountExpireNotifyService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * <pre>
 * 重资产账户有效期过期回调服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/19
 */
@Slf4j
@Service
public class SkzxAccountExpireNotifyServiceImpl implements IAccountExpireNotifyService {

    @Resource
    private CommonService commonService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private SkzxQueryCreditService queryCreditService;

    @Override
    public String channel() {
        return SystemChannel.SKZX.getChannel();
    }

    @Override
    public void notify(AccountExpireRabbitMqRequest request) {
        log.info("360数科智信重资产账户有效期消息:{}", JSONObject.toJSON(request));

        //查询授信信息
        UserApply applyLocalData = userApplyWrapMapper.getUserApply(request.getUid(), request.getChannel());
        QueryCreditRequest qcr = new QueryCreditRequest();
        qcr.setUserId(applyLocalData.getCuid());
        qcr.setApplyNo(applyLocalData.getSerial());
        final SkzxQueryCreditResponse queryCreditResponse = queryCreditService.handle(qcr);

        //通知第三方
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(SkzxConstants.BIZ_REQUEST_METHOD, "changeCreditProduct");
        commonService.egressPost(SystemChannel.SKZX.getChannel(), "availableQuotaChangeNotify", CreditQueryMapping.INSTANCE.toChangeCreditProductNotifyReq(queryCreditResponse), null, null);
    }
}

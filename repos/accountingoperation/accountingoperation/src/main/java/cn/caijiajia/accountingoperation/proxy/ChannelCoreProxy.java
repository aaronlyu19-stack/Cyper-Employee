package cn.caijiajia.accountingoperation.proxy;

import cn.caijiajia.channelcore.entity.webvo.defaults.YzfWithHoldApplyResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.YzfWithHoldResultResp;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.feignclient.ChannelcoreFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @description: 1
 * @author: xiajiyun
 * @createDate: 2021-08-11 4:45 下午
 */
@Service
@Slf4j
public class ChannelCoreProxy {

    @Autowired
    private ChannelcoreFeignClient channelcoreFeignClient;


    /**
     * 代扣申请
     *
     * @param orderNo
     * @param deductSeqNo
     * @return
     */
    public YzfWithHoldApplyResp withHoldApply(String orderNo, String deductSeqNo) {
        log.info("调用channelcore代扣申请提交， 入参 orderNo = {}， deductSeqNo = {}", orderNo, deductSeqNo);
        YzfWithHoldApplyResp yzfWithHoldApplyResp = channelcoreFeignClient.withHoldApply(orderNo, deductSeqNo);
        log.info("调用channelcore代扣申请提交, 返回 = {}", JSON.toJSONString(yzfWithHoldApplyResp));
        // 这里不做业务状态校验，让定时任务去查询结果
        if(Objects.isNull(yzfWithHoldApplyResp)){
            throw new CjjClientException(9999, String.format("%s: 代扣申请返回为空", orderNo));
        }
//        else if(!RespChannelCoreCode.STATUS_S.getCode().equals(yzfWithHoldApplyResp.getResult())){
//            throw new CjjClientException(9999, String.format("%s: %s", orderNo, yzfWithHoldApplyResp.getReasonMsg()));
//        }
        return yzfWithHoldApplyResp;
    }

    /**
     * 代扣结果查询
     *
     * @param orderNo
     * @param deductSeqNo
     * @return
     */
    public YzfWithHoldResultResp withHoldResult(String orderNo, String deductSeqNo) {
        log.info("调用channelcore代扣结果查询， 入参 orderNo = {}， deductSeqNo = {}", orderNo, deductSeqNo);
        YzfWithHoldResultResp yzfWithHoldResultResp = channelcoreFeignClient.withHoldResult(orderNo, deductSeqNo);
        log.info("调用channelcore代扣结果查询, 返回 = {}", JSON.toJSONString(yzfWithHoldResultResp));
        return yzfWithHoldResultResp;
    }


}

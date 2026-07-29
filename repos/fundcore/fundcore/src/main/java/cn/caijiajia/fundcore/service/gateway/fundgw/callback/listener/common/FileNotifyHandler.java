package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用于接受文件上传结果回调
 *
 * Created by huangshimin on 2021-02-20.
 */
@Slf4j
@Service
@SupportBizEnum(supportBiz = BizSupportEnum.FILE_NOTIFY)
public class FileNotifyHandler extends DefaultFundgwCallbackHandler<CreditApplyResult> {

    @Autowired
    private TransLogService transLogService;

    /**
     * 获取bsKey
     *
     * @param event
     * @return
     */
    @Override
    protected String getBsKey(FundGwCallbackEvent event) {
        // 目前只支持中邮的
        return "fundcore_psbcxj_idCard_modify";
    }

    @Override
    protected String getBizSerial(FundGwCallbackEvent event, CreditApplyResult result) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = transLogExample.createCriteria().andSerialNoEqualTo(result.getApplyNo());
        if (transLogService.getCommonSwitch()) {
            criteria.andBankEqualTo(event.getBank().name());
        }
        List<TransLog> transLogs = transLogService.selectTransLogs(transLogExample);
        if (CollectionUtils.isNotEmpty(transLogs)) {
            return transLogs.get(0).getBizSerial();
        }
        return null;
    }

    @Override
    public JSONObject buildBody(CreditApplyResult result) {
        return null;
    }
}

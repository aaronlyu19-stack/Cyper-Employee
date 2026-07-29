package cn.caijiajia.fundcore.service.standard.notify.check;

import cn.caijiajia.fundcore.service.fundcore.common.inter.IBankName;
import cn.caijiajia.fundcore.service.standard.bo.NotifyCheckResultBo;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;

/**
 * @author zengxiaojie
 */
public interface INotifyCheckService extends IBankName {

    /**
     * 推送校验
     * @param notifyResult
     * @return
     */
    NotifyCheckResultBo check(NotifyResultBo notifyResult);

}

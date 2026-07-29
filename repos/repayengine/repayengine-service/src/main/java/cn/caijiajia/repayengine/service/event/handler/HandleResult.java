package cn.caijiajia.repayengine.service.event.handler;

import cn.caijiajia.repayengine.common.enums.HandleStatus;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.Data;

/**
 * @author houjun
 * @date 2018/6/5 13:37
 */
@Data
public class HandleResult {

    private HandleStatus handleStatus;
    private String handleMsg;


    public static HandleResult success() {
        HandleResult hr = new HandleResult();
        hr.setHandleStatus(HandleStatus.SUCCESS);
        hr.setHandleMsg("处理成功");
        return hr;
    }
    public static HandleResult finish(String msg) {
        HandleResult hr = new HandleResult();
        hr.setHandleStatus(HandleStatus.SUCCESS);
        hr.setHandleMsg(msg);
        return hr;
    }

    public static HandleResult retry(String handleMsg) {
        HandleResult hr = new HandleResult();
        hr.setHandleStatus(HandleStatus.RETRY);
        hr.setHandleMsg(handleMsg);
        return hr;
    }


    public static HandleResult fail(String handleMsg) {
        HandleResult hr = new HandleResult();
        hr.setHandleStatus(HandleStatus.FAILED);
        hr.setHandleMsg(TradeUtils.nvl(handleMsg, "处理失败"));
        return hr;
    }
}

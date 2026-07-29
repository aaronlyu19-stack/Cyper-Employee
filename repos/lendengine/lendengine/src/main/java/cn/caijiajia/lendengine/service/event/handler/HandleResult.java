package cn.caijiajia.lendengine.service.event.handler;

import cn.caijiajia.lendengine.constant.HandleStatus;
import cn.caijiajia.lendengine.util.LEUtils;
import lombok.Data;

/**
 * @Auther: houjun
 * @Date: 2018/6/5 13:37
 * @Description:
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

    public static HandleResult retry(String handleMsg) {
        HandleResult hr = new HandleResult();
        hr.setHandleStatus(HandleStatus.RETRY);
        hr.setHandleMsg(handleMsg);
        return hr;
    }


    public static HandleResult fail(String handleMsg) {
        HandleResult hr = new HandleResult();
        hr.setHandleStatus(HandleStatus.FAILED);
        hr.setHandleMsg(LEUtils.nvl(handleMsg, "处理失败"));
        return hr;
    }
}

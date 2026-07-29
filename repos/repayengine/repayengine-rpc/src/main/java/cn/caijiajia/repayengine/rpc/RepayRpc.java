package cn.caijiajia.repayengine.rpc;

import cn.caijiajia.framework.rpc.BaseRpc;
import cn.caijiajia.repayengine.domain.req.RepayApplyResultReq;
import cn.caijiajia.repayengine.domain.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.domain.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.domain.resp.RepayApplySubmitResp;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.validation.Valid;
import java.util.HashMap;

/**
 * 还款申请相关
 *
 * @author limingliang
 * @date 2018/12/3 16:50
 */

@Service
public class RepayRpc extends BaseRpc {

    private static final String URL_REPAY_APPLY_SUBMIT = "/repay/apply_submit";
    private static final String URL_REPAY_APPLY_RESULT = "/repay/apply_result";

    @Value("${url.repayengine}")
    private String repayengine;

    /**
     * 还款申请提交
     */
    public RepayApplySubmitResp repayApplySubmit(@Valid RepayApplySubmitReq req) {
        String rtnMsg = this.getHttpClient().doPost(repayengine + URL_REPAY_APPLY_SUBMIT, req);
        if (StringUtils.isBlank(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, RepayApplySubmitResp.class);
    }

    /**
     * 还款申请结果查询<br />
     * 注：入参两参数只需传一个即可
     */
    public RepayApplyResultResp repayApplyResult(@Valid RepayApplyResultReq req) {
        String rtnMsg = this.getHttpClient().doGet(repayengine + URL_REPAY_APPLY_RESULT,
                JSON.parseObject(JSON.toJSONString(req), HashMap.class));
        if (StringUtils.isBlank(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, RepayApplyResultResp.class);
    }
}

package cn.caijiajia.lendengine.rpc.function;

import cn.caijiajia.framework.rpc.BaseRpc;
import cn.caijiajia.lendengine.common.bo.LendPurpose;
import cn.caijiajia.lendengine.common.req.*;
import cn.caijiajia.lendengine.common.resp.*;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.validation.Valid;
import java.util.List;

@Service
public class LendEngineFunctionRpc extends BaseRpc {

    @Value("${url.lendengine}")
    private String lendengineUrl;

    private static final String URL_FUNCTION_LIMIT_DETAIL="/function/limit_detail";
    private static final String URL_FUNCTION_ACTUAL_ACCOUNT="/function/actual_account";
    private static final String URL_FUNCTION_AVAILABLE_LIMIT="/function/availableLimit";
    private static final String URL_FUNCTION_PRODUCT_ID="/function/productId";
    private static final String URL_FUNCTION_GROUP_ID="/function/groupId";
    private static final String URL_FUNCTION_ACTUAL_ACCOUNT_TYPE="/function/actualAccType";
    private static final String URL_FUNCTION_CALC_REWARD_AMOUNT="/function/calcRewardAmount";
    private static final String URL_FUNCTION_LEND_APPLY_CONFIRMED="/function/lendApplyConfirmed";
    private static final String URL_CHECK_OPEN_ACCOUNT="/function/check_open_account";
    private static final String URL_GET_LEND_PURPOSE="/function/getLendPurpose/%s";



    /**
     * 计算全局各账户额度详细信息
     *
     * @param req
     * @return 不为 Null
     */
    public LimitDetailResp getLimitDetail(@Valid LimitDetailReq req) {
        String rtnMsg = this.getHttpClient().doGet(lendengineUrl + URL_FUNCTION_LIMIT_DETAIL,
                LendengineCommonUtils.toMap(JSON.toJSONString(req)));
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, LimitDetailResp.class);
    }

    /**
     * 获取账户
     *
     * @param req
     * @return
     */
    public ActualAccountResp getActualAccount(@Valid FunctionReq req) {
        String rtnMsg = this.getHttpClient().doGet(lendengineUrl + URL_FUNCTION_ACTUAL_ACCOUNT,
                LendengineCommonUtils.toMap(JSON.toJSONString(req)));
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, ActualAccountResp.class);
    }

    /**
     * 获取可用额度
     *
     * @param req
     * @return
     */
    public AvailableLimitResp getAvailableLimit(@Valid AvailableLimitReq req) {
        String rtnMsg = this.getHttpClient().doGet(lendengineUrl + URL_FUNCTION_AVAILABLE_LIMIT,
                LendengineCommonUtils.toMap(JSON.toJSONString(req)));
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, AvailableLimitResp.class);
    }

    /**
     * 获取真实账户
     *
     * @param req
     * @return
     */
    public String getActualAccType(@Valid FunctionReq req) {
        return this.getHttpClient().doGet(lendengineUrl + URL_FUNCTION_ACTUAL_ACCOUNT_TYPE,
                LendengineCommonUtils.toMap(JSON.toJSONString(req)));
    }

    /**
     * 获取productId
     *
     * @param req
     * @return
     */
    public Integer getProductId(@Valid FunctionReq req) {
        String rtnMsg =  this.getHttpClient().doGet(lendengineUrl + URL_FUNCTION_PRODUCT_ID,
                LendengineCommonUtils.toMap(JSON.toJSONString(req)));
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return Integer.valueOf(rtnMsg);
    }

    /**
     * 获取账户
     *
     * @param req
     * @return
     */
    public Integer getGroupId(@Valid FunctionReq req) {
        String rtnMsg =  this.getHttpClient().doGet(lendengineUrl + URL_FUNCTION_GROUP_ID,
                LendengineCommonUtils.toMap(JSON.toJSONString(req)));
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return Integer.valueOf(rtnMsg);
    }

    /**
     * 获取红包返现金额
     *
     * @param req
     * @return
     */
    public Integer calcRewardAmount(@Valid CalcRewardAmountReq req) {
        String rtnMsg =  this.getHttpClient().doGet(lendengineUrl + URL_FUNCTION_CALC_REWARD_AMOUNT,
                LendengineCommonUtils.toMap(JSON.toJSONString(req)));
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return Integer.valueOf(rtnMsg);
    }

    /**
     * 获取借款用途
     *
     * @param assetBank
     * @return
     */
    public List<LendPurpose> getLendPurpose(@Valid String assetBank) {
        String rtnMsg =  this.getHttpClient().doGet(String.format(lendengineUrl + URL_GET_LEND_PURPOSE, assetBank));
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSONArray.parseArray(rtnMsg,LendPurpose.class);
    }

    /**
     * 接口已删除
     *
     * @deprecated 接口已删除
     */
    @Deprecated
    public LendApplyConfirmResp lendApplyConfirmed(@Valid LendApplyConfirmReq req) {
        String rtnMsg = this.getHttpClient().doPost(lendengineUrl + URL_FUNCTION_LEND_APPLY_CONFIRMED,req);
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, LendApplyConfirmResp.class);
    }

    /**
     * 开户
     *
     * @param req
     * @return
     */
    public CheckOpenAccountResp checkOpenAccount(@Valid CheckOpenAccountReq req) {
        String rtnMsg = this.getHttpClient().doPost(lendengineUrl + URL_CHECK_OPEN_ACCOUNT,req);
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, CheckOpenAccountResp.class);
    }
}



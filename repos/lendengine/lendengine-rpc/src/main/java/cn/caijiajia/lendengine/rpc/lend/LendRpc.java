package cn.caijiajia.lendengine.rpc.lend;

import cn.caijiajia.framework.rpc.BaseRpc;
import cn.caijiajia.lendengine.common.req.ApplyLendReq;
import cn.caijiajia.lendengine.common.req.GetLendResultReq;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.common.req.LendGetStageListReq;
import cn.caijiajia.lendengine.common.req.LendGetUserCardDataReq;
import cn.caijiajia.lendengine.common.req.LendGetUserLendDataReq;
import cn.caijiajia.lendengine.common.req.LendSchemeTrailReq;
import cn.caijiajia.lendengine.common.req.LendSubmitReq;
import cn.caijiajia.lendengine.common.req.PreLendConfirmReq;
import cn.caijiajia.lendengine.common.req.QueryLendFailReasonReq;
import cn.caijiajia.lendengine.common.req.SendVCodeReq;
import cn.caijiajia.lendengine.common.resp.ApplyLendResp;
import cn.caijiajia.lendengine.common.resp.GetLendResultResp;
import cn.caijiajia.lendengine.common.resp.LendConfirmResp;
import cn.caijiajia.lendengine.common.resp.LendFailReasonResp;
import cn.caijiajia.lendengine.common.resp.LendGetStageListResp;
import cn.caijiajia.lendengine.common.resp.LendGetUserCardDataResp;
import cn.caijiajia.lendengine.common.resp.LendGetUserLendDataResp;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.lendengine.common.resp.LendSubmitResp;
import cn.caijiajia.lendengine.common.resp.PreLendConfirmResp;
import cn.caijiajia.lendengine.common.resp.SendVCodeResp;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.validation.Valid;

/**
 * @Auther: guoxijin
 * @Date: 2018/6/11 16:50
 * @Description:
 */

@Service
public class LendRpc extends BaseRpc {

    @Value("${url.lendengine}")
    private String lendengineUrl;

    private static final String URL_USER_LEND_DATA="/lend/user_lend_data";
    private static final String URL_LEND_SCHEME="/lend/lend_scheme";
    private static final String URL_GET_STAGE_LIST="/lend/stage_list";
    private static final String URL_USER_CARDS="/lend/user_cards";
    private static final String URL_LEND_SUBMIT="/lend/lend_submit";
    private static final String URL_LEND_CONFIRM="/lend/lend_confirm";
    private static final String URL_APPLY_LEND="/lend/apply_lend";
    private static final String URL_SEND_V_CODE="/lend/send_vcode";
    private static final String URL_LEND_RESULT="/lend/lend_result";
//    private static final String URL_CHANGE_CARD="/lend/change_card";
    private static final String URL_PRE_LEND_CONFIRM="/lend/pre_lend_confirm";
    private static final String URL_LEND_FAILS_REASONS="/lend/lend_fails_reasons";


    /**
     * 获取借款数据
     *
     * @param req
     * @return
     */
    public LendGetUserLendDataResp getUserLendData(@Valid LendGetUserLendDataReq req) {

        String rtnMsg = this.getHttpClient().doGet(lendengineUrl + URL_USER_LEND_DATA,
                LendengineCommonUtils.toMap(JSON.toJSONString(req)));
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, LendGetUserLendDataResp.class);
    }
    /**
    * 查询借款结果
    *
    * @param req
    * @return
    */
    public GetLendResultResp getLendResult(@Valid GetLendResultReq req) {

        String rtnMsg=this.getHttpClient().doGet(lendengineUrl+URL_LEND_RESULT,
                LendengineCommonUtils.toMap(JSON.toJSONString(req)));
        if(StringUtils.isEmpty(rtnMsg)){
            return null;
        }
        return JSON.parseObject(rtnMsg,GetLendResultResp.class);

    }



    /**
     * 获取借款方案试算
     *
     * @param req
     * @return
     */
    public LendSchemeTrailResp trailLendScheme(@Valid LendSchemeTrailReq req) {
        String rtnMsg = this.getHttpClient().doGet(lendengineUrl + URL_LEND_SCHEME,
                LendengineCommonUtils.toMap(JSON.toJSONString(req)));
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, LendSchemeTrailResp.class);
    }


    /**
     * 提交借款
     *
     * @param req
     * @return
     */
    public LendSubmitResp submitLend(@Valid LendSubmitReq req) {
        String rtnMsg = this.getHttpClient().doPost(lendengineUrl + URL_LEND_SUBMIT,req);
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, LendSubmitResp.class);

    }

//    /**
//     * 切换卡片
//     *
//     * @param req
//     * @return
//     */
//    public ChangeCardResp changeCard(@Valid ChangeCardReq req) {
//        String rtnMsg = this.getHttpClient().doPost(lendengineUrl + URL_CHANGE_CARD,req);
//        if (StringUtils.isEmpty(rtnMsg)) {
//            return null;
//        }
//        return JSON.parseObject(rtnMsg, ChangeCardResp.class);
//    }



    /**
     * 确认借款前置逻辑
     *
     * @param req
     * @return
     */
    public PreLendConfirmResp preLendConfirm(@Valid PreLendConfirmReq req) {
        String rtnMsg = this.getHttpClient().doPost(lendengineUrl + URL_PRE_LEND_CONFIRM,req);
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, PreLendConfirmResp.class);
    }

    /**
     * 获取卡信息(必须在调用获取借款数据之后)
     *
     * @param req
     * @return
     */
    public LendGetUserCardDataResp getUserCards(@Valid LendGetUserCardDataReq req) {
        String rtnMsg = this.getHttpClient().doGet(lendengineUrl + URL_USER_CARDS,
                LendengineCommonUtils.toMap(JSON.toJSONString(req)));
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, LendGetUserCardDataResp.class);

    }

    /**
     * 还享花、闪付 确认借款
     * @return
     */
    public ApplyLendResp applyLend(@Valid ApplyLendReq req){
        String rtnMsg = this.getHttpClient().doPost(lendengineUrl + URL_APPLY_LEND,req);
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, ApplyLendResp.class);
    }

    /**
     * 借款确认
     *
     * @param req
     * @return
     */
    public LendConfirmResp confirmLend(@Valid LendConfirmReq req) {
        String rtnMsg = this.getHttpClient().doPost(lendengineUrl + URL_LEND_CONFIRM,req);
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, LendConfirmResp.class);

    }

    public LendGetStageListResp getStageList(@Valid LendGetStageListReq req){
        String rtnMsg = this.getHttpClient().doGet(lendengineUrl + URL_GET_STAGE_LIST,
                LendengineCommonUtils.toMap(JSON.toJSONString(req)));
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, LendGetStageListResp.class);
    }


    /**
     * 接口已删除
     *
     * @deprecated 接口已删除
     */
    @Deprecated
    public SendVCodeResp sendVCode(@Valid SendVCodeReq req){
        String rtnMsg = this.getHttpClient().doPost(lendengineUrl + URL_SEND_V_CODE,req);
        if (StringUtils.isEmpty(rtnMsg)) {
            return null;
        }
        return JSON.parseObject(rtnMsg, SendVCodeResp.class);
    }

    /**
     * 查询放款失败原因
     *
     * @param reasonReq
     * @return
     */
    public LendFailReasonResp queryLendFailReasons(QueryLendFailReasonReq reasonReq) {
        String result = this.getHttpClient().doPost(lendengineUrl + URL_LEND_FAILS_REASONS, reasonReq);

        if (StringUtils.isEmpty(result)) {
            return null;
        }

        return JSON.parseObject(result, LendFailReasonResp.class);
    }
}

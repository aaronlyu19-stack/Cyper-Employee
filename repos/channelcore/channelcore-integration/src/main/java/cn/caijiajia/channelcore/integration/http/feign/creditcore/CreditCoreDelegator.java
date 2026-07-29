package cn.caijiajia.channelcore.integration.http.feign.creditcore;

import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;


/**
 * <pre>
 * 调用CreditCore应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/16
 */
@Slf4j
@Component("channelCreditCoreDelegator")
public class CreditCoreDelegator {

    @Autowired
    private CreditcoreFeignClient creditcoreFeignClient;

    /**
     * 身份证正面OCR
     */
    private static final String ID_CARD_FRONT_OCR_NAME = "ID_CARD_FRONT_OCR";
    /**
     * 身份证反面OCR
     */
    private static final String ID_CARD_BACK_OCR_NAME = "ID_CARD_BACK_OCR";
    /**
     * 身份证正面OCR识别
     */
    private static final String ID_CARD_FRONT_OCR = "IdCardFrontOcr";
    /**
     * 身份证反面识别
     */
    private static final String ID_CARD_BACK_OCR = "IdCardBackOcr";


    /**
     * 身份证ocr
     *
     * @param uid      用户uid
     * @param token    tokenId
     * @param positive 身份证正面照片Base64
     * @param negative 身份证反面照片Base64
     */
    public IdCardOcrResp idCardOcr(String uid, String token, String supplier, String positive, String negative) {
        IdCardOcrResp idCardOcrResp = new IdCardOcrResp();
        // 身份证正面ocr
        JSONObject idCardFrontParam = new JSONObject();
        idCardFrontParam.put("imgPackage", positive);
        JSONObject idCardFrontOcr = this.dataCollect(uid, ID_CARD_FRONT_OCR_NAME, token, supplier, idCardFrontParam, ID_CARD_FRONT_OCR);
        if (idCardFrontOcr != null) {
            idCardOcrResp.setBirthday(idCardFrontOcr.getString("birthday"));
            idCardOcrResp.setAddress(idCardFrontOcr.getString("address"));
            idCardOcrResp.setGender(idCardFrontOcr.getString("gender"));
            idCardOcrResp.setNation(idCardFrontOcr.getString("nation"));
            idCardOcrResp.setCardId(idCardFrontOcr.getString("cardId"));
            idCardOcrResp.setName(idCardFrontOcr.getString("name"));
        }
        // 身份证反面ocr
        JSONObject idCardBackParam = new JSONObject();
        idCardBackParam.put("imgPackage", negative);
        JSONObject idCardBackOcr = this.dataCollect(uid, ID_CARD_BACK_OCR_NAME, token, supplier, idCardBackParam, ID_CARD_BACK_OCR);
        if (idCardBackOcr != null) {
            idCardOcrResp.setAgency(idCardBackOcr.getString("agency"));
            idCardOcrResp.setValidDate(idCardBackOcr.getString("validDate"));
        }
        return idCardOcrResp;
    }

    /**
     * 身份证ocr
     *
     * @param uid      用户uid
     * @param token    tokenId
     * @param positive 身份证正面照片Base64
     */
    public IdCardOcrResp idCardFrontOcr(String uid, String token, String supplier, String positive) {
        IdCardOcrResp idCardOcrResp = new IdCardOcrResp();
        // 身份证正面ocr
        JSONObject idCardFrontParam = new JSONObject();
        idCardFrontParam.put("imgPackage", positive);
        JSONObject idCardFrontOcr = this.dataCollect(uid, ID_CARD_FRONT_OCR_NAME, token, supplier, idCardFrontParam, ID_CARD_FRONT_OCR);
        if (idCardFrontOcr != null) {
            idCardOcrResp.setBirthday(idCardFrontOcr.getString("birthday"));
            idCardOcrResp.setAddress(idCardFrontOcr.getString("address"));
            idCardOcrResp.setGender(idCardFrontOcr.getString("gender"));
            idCardOcrResp.setNation(idCardFrontOcr.getString("nation"));
            idCardOcrResp.setCardId(idCardFrontOcr.getString("cardId"));
            idCardOcrResp.setName(idCardFrontOcr.getString("name"));
        }
        return idCardOcrResp;
    }

    /**
     * 资信数据采集
     *
     * @param uid        用户uid
     * @param creditName 资信名称
     * @param token      tokenId
     * @param supplier   供应商
     * @param param      调用资信是输入参数
     */
    public JSONObject dataCollect(String uid, String creditName, String token, String supplier, JSONObject param, String bizKey) {
        CreditDataCollectReq<JSONObject> infoReq = new CreditDataCollectReq<>();
        infoReq.setUid(uid);
        infoReq.setCreditName(creditName);
        infoReq.setTokenId(token);
        infoReq.setSupplier(supplier);
        infoReq.setParam(param);
        final CreditDataCollectResp creditDataCollectResp = creditcoreFeignClient.dataCollect(infoReq);
        if (creditDataCollectResp != null && CreditCollectStatusEnum.SUCCESS.equals(creditDataCollectResp.getCollectStatus())) {
            if (creditDataCollectResp.getData() != null && creditDataCollectResp.getData().containsKey(bizKey)) {
                return JSONObject.parseObject(creditDataCollectResp.getData().get(bizKey).toString());
            }
        }
        return null;
    }

    /**
     * 推送数据并获取LBS信息
     * @param infoReq infoReq
     * @return result
     */
    @FlowNode(nodeId = FlowNodeConstants.CREDIT_PUSH_AND_GET_LBS, contextSourceType = ContextSourceType.METHOD_PARAM)
    public CreditDataCollectResp dataCollect(CreditDataCollectReq<JSONObject> infoReq) {
        return creditcoreFeignClient.dataCollect(infoReq);
    }
}

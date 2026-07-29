package cn.caijiajia.fundcore.service.fundcore.bindcard.bank;

import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.fundcore.bo.resp.UserStatusQueryResp;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class SrcbCheckBindCardService {

    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private TransLogService transLogService;

    @Autowired
    private IObtainDataService obtainDataService;

    public boolean userStatusCheck(String bizSerial, TryBindCardReq tryBindCardReq) {
        TransLog transLog = transLogService.getTransLog(tryBindCardReq.getUid(), TransType.USER_STATUS_CHECK.toString());

        if (transLog != null &&
                !StatusEnum.SUCCESS.name().equals(transLog.getResult())) {
            return false;
        }

        UserStatusQueryResp userStatusQueryResp = userStatusQuery(tryBindCardReq);
        if (userStatusQueryResp == null || StatusEnum.FAIL.equals(userStatusQueryResp.getStatus())) {
            throw new RuntimeException("资方网关返回异常");
        }
        insertTransLogRecord(bizSerial, tryBindCardReq, userStatusQueryResp);

        if (!YesNoEnum.YES.name().equals(userStatusQueryResp.getUserAbleBindCard())) {
            return false;
        }
        return true;
    }

    /**
     * 发送报文，获取用户状态信息
     *
     * @param tryBindCardReq
     * @return
     */
    public UserStatusQueryResp userStatusQuery(TryBindCardReq tryBindCardReq) {
        // 申请流水号
        String requestNo = sequenceUtil.getSeqNo(tryBindCardReq.getBank(), BizSupportEnum.TRY_BIND_CARD);

        // 绑卡申请取数
        Map<String, Object> params = new HashMap<>();
        params.put("uid", tryBindCardReq.getUid());
        params.put("cardNo", tryBindCardReq.getCardNo());
        JSONObject data = obtainDataService.obtainData(tryBindCardReq.getBank(), ObtainTypeEnum.TRY_BIND_CARD, params);

        // 脚本所需参数
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.TRY_BIND_CARD_REQ, JSONObject.toJSONString(tryBindCardReq));
        dataJson.put(GwParamKeyConstant.BIND_CARD_REQUEST_NO, requestNo);
        dataJson.put(GwParamKeyConstant.UID, tryBindCardReq.getUid());
        dataJson.put(GwParamKeyConstant.DATA, data);

        return fundGatewayAdaptor.sendMsg(tryBindCardReq.getBank(), TransCodeEnum.USER_REGISTER_QUERY,
                JSONObject.toJSONString(dataJson), UserStatusQueryResp.class);
    }

    public void insertTransLogRecord(String bizSerial, TryBindCardReq tryBindCardReq, UserStatusQueryResp resp) {
        //添加绑卡申请失败新增trans_log记录逻辑
        TransLog transLog = packageTransLog(bizSerial, tryBindCardReq, resp);
        transLogService.insertTransLog(transLog);
    }


    /**
     * 封装trans_log
     *
     * @param bizSerial
     * @param tryBindCardReq
     * @param resp
     * @return
     */
    private TransLog packageTransLog(String bizSerial, TryBindCardReq tryBindCardReq, UserStatusQueryResp resp) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(bizSerial);
        transLog.setCardNo(tryBindCardReq.getCardNo());
        transLog.setCardType(CardType.DEBIT.toString());
        transLog.setCertificateNo(tryBindCardReq.getIdNumber());
        transLog.setName(tryBindCardReq.getUserName());
        transLog.setUid(tryBindCardReq.getUid());
        transLog.setTransType(TransType.USER_STATUS_CHECK.toString());
        transLog.setSubTransType(tryBindCardReq.getBank() + "_" + TransType.USER_STATUS_CHECK.toString());
        transLog.setBank(tryBindCardReq.getBank());
        transLog.setMerchDate(new Date());
        transLog.setResult(TransResultStatus.FAILED.toString());
        transLog.setResult(YesNoEnum.YES.name().equals(resp.getUserAbleBindCard()) ? TransResultStatus.SUCCESS.toString() : TransResultStatus.FAILED.toString());
        transLog.setRespCode(resp.getRetCode());
        transLog.setMessage(StringUtils.isBlank(resp.getRetMsg()) ? "" : resp.getRetMsg());
        transLog.setRespInfo(resp.toString());
        return transLog;

    }

}

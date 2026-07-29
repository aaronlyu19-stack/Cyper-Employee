package cn.caijiajia.fundcore.service.gateway.fundgw.service;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author machi
 */
@Service
@SupportBank(value = BankEnum.ZBBANK)
public class FundStandardFundgwSendMsgServiceImpl implements IFundgwSendMsgService{

    @Autowired
    private SequenceUtil sequenceUtil;

    @Override
    public String preSendMsgHandle(String bank, String request) {
        JSONObject jsonRequest = JSON.parseObject(request);
        jsonRequest.put(GwParamKeyConstant.ZB_TRANS_SERIAL, sequenceUtil.getSeqNo(bank, BizSupportEnum.FILE_TRANSFER));
        return JSON.toJSONString(jsonRequest);
    }
}

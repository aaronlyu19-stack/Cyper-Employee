package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.ccicbank;

import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ContractConstant;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 富邦个人信息使用授权书
 *
 * @author 胡彪
 * @date 2019-09-28
 */
@Slf4j
@Service
public class CcicbankDadibaoxianEsignService implements IESignMsgSendService {


    @Override
    public void param(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo, Map<String, Object> param) {
        param.put(ContractConstant.SIGN_DATE, DateUtils.dateToString(lendTransBo.getLendProcess().getDocTime(), DateStyle.YYYY_MM_DD_CN));
        param.put(ContractConstant.SIGN_DAY, DateUtils.dateToString(lendTransBo.getLendProcess().getDocTime(), DateStyle.YYYY_MM_DD_CN));

    }

}

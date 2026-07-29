package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.sdictktrust;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import static cn.caijiajia.fundcore.constant.ContractConstant.*;

/**
 * 国投泰康信托-保证合同
 */
@Service
public class SdictktrustBzhtContractEsignService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(lendForm.getUid());
        return EsignMsg.builder().bizSerial(lendForm.getStageOrderNo())
                .borrowerUid(lendForm.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair("false")
                .param(buildParams(lendTransBo, userInfo)).build();
    }

    private Map<String, Object> buildParams(LendTransBo lendTransBo, UserApplyInfoResp userInfo) {
        LendForm lendForm = lendTransBo.getLendForm();
        Map<String, Object> params = Maps.newHashMap();
        params.put(USER_NAME, userInfo.getName());
        params.put(CONTRACT_NO_NEW, lendForm.getStageOrderNo());
        params.put(PRINCIPLE, MoneyUtil.fen2YuanString(lendForm.getAmount()));
        DateFormat dateFormat = new SimpleDateFormat("yyyy年MM月dd日");
        if(lendTransBo.getLendProcess() == null || lendTransBo.getLendProcess().getLendResult() == null ||
                lendTransBo.getLendProcess().getLendResult().getActualLendDt() == null) {
            params.put(SIGN_DAY, dateFormat.format(new Date()));
        }else {
            params.put(SIGN_DAY, dateFormat.format(lendTransBo.getLendProcess().getLendResult().getActualLendDt()));
        }
        params.put(NUMBER, lendTransBo.getContractNo());

        return params;
    }

}

package cn.caijiajia.fundcore.service.fundcore.register;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Slf4j
@Service
public class CommonUserRegisterService {

    @Autowired
    private IObtainDataService obtainDataService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    /**
     * 用户注册
     *
     * @return
     */
    public UserRegisterResult userRegister(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.LEND_FORM, JSONObject.toJSONString(lendForm));
        dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
        dataJson.put(GwParamKeyConstant.REGISTER_NO, lendTransBo.getLendProcess().getRegisterNo());

        //体系化取数
        String mobile = obtainUserInfoService.getUserInfo(lendForm.getUid()).getMobile();
        dataJson.put(GwParamKeyConstant.UID,lendForm.getUid());
        dataJson.put(GwParamKeyConstant.MOBILE,mobile);

        return fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.USER_REGISTER,
                JSONObject.toJSONString(dataJson), UserRegisterResult.class);
    }

    /**
     * 用户注册查询
     *
     * @return
     */
    public UserRegisterResult userRegisterQuery(LendTransBo lendTransBo) {
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.REGISTER_NO, lendTransBo.getLendProcess().getRegisterNo());
        return fundGatewayAdaptor.sendMsg(lendTransBo.getLendForm().getBank(), TransCodeEnum.USER_REGISTER_QUERY,
                JSONObject.toJSONString(dataJson), UserRegisterResult.class);
    }

}

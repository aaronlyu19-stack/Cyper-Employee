package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.srcbank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.DefaultBlankEsignService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

/**
 * 个人信息查询及使用授权书
 *
 * @author 胡彪
 * @date 2019-09-28
 */
@Slf4j
@Service
public class SrcbankGrxxcxjsqsEsignService extends DefaultBlankEsignService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Override
    protected Map<String, Object> buildEsignParam(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        UserApplyInfoResp resp = obtainUserInfoService.getUserInfo(lendForm.getUid());
        Map<String, Object> params = Maps.newHashMap();
        params.put("userName", resp.getName());
        params.put("userIdNo", resp.getIdentificationNo());
        params.put("signDay", DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_CN));
        params.put("contractNoNew", lendForm.getStageOrderNo());
        params.put("orderNo",lendForm.getStageOrderNo());
        return params;
    }
}

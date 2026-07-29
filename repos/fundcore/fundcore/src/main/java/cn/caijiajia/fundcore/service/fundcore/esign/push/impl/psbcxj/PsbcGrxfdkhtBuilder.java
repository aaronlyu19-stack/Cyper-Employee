package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.psbcxj;

import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.DefaultEsignBaseBuilder;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation.ESignTemplateCode;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;

import java.util.Date;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.ContractConstant.SIGN_DATE;
import static cn.caijiajia.fundcore.constant.ContractConstant.SIGN_DAY;


@ESignTemplateCode(value = {"zyxj_grxfdkht", "zyxj_khzqqrs", "360jietiao_zxsqs"})
public class PsbcGrxfdkhtBuilder extends DefaultEsignBaseBuilder {
    @Override
    public Map<String, Object> build(LendTransBo lendTransBo) {
        Map<String, Object> paramsMap = super.build(lendTransBo);
        paramsMap.put(SIGN_DAY, DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD));
        paramsMap.put(SIGN_DATE, DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD));
        return paramsMap;
    }
}

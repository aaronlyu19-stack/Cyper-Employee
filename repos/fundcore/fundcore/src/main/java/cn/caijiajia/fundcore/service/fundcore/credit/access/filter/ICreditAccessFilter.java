package cn.caijiajia.fundcore.service.fundcore.credit.access.filter;

import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.CreditAccessEnum;

/**
 * 授信准入过滤器
 *
 * @Author wangjingyuan
 * @Date 2019-10-25 18:35
 * @Version 1.0
 **/
public interface ICreditAccessFilter {

    /**
     * 是否可授信
     *
     * @param creditInfo
     * @return
     */
    Tuple<CreditAccessEnum, String> isCreditAccess(CreditInfo creditInfo, LendTransBo lendTransBo);

}

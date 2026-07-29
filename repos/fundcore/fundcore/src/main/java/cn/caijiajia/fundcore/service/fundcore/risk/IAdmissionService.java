package cn.caijiajia.fundcore.service.fundcore.risk;

import cn.caijiajia.bankgateway.common.constant.MissingDataEnum;
import cn.caijiajia.bankgateway.common.req.QueryAdmissionResultReq;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;

import java.util.List;

/**
 * Created by zhanghao on 2019/11/26.
 */
public interface IAdmissionService {

    ThreadLocal<UserApplyInfoResp> USER_INFO = ThreadLocal.withInitial(() -> null);

    List<MissingDataEnum> queryMissingData(QueryAdmissionResultReq req);
}

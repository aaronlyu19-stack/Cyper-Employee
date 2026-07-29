package cn.caijiajia.payment.service.manage;

import cn.caijiajia.payment.domain.bo.manage.mgr.MgrLogBo;
import cn.caijiajia.payment.common.resp.PageResp;

public interface LogService {


    PageResp<MgrLogBo> getLogList(MgrLogBo LogListBo);
}

package cn.caijiajia.repayfront.service;

import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;

/**
 * Created by zengxiaojie on 2019/07/05.
 * 结清服务类
 */
public interface IClearRepayService {

    void handler(RepayOrderBo repayOrderBo);

}

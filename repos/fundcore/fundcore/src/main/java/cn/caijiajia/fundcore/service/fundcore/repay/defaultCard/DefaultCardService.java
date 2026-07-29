package cn.caijiajia.fundcore.service.fundcore.repay.defaultCard;

import cn.caijiajia.bankgateway.common.bo.DefaultCardInfo;
import cn.caijiajia.bankgateway.common.bo.GetDefaultCard;

/**
 * @Description: 获取默认卡
 * @Author: zhanghua
 * @CreateDate: 2019/5/9 10:35 AM
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/5/9 10:35 AM
 * @UpdateRemark:
 * @Version: 1.0
 */
public interface DefaultCardService {

    public DefaultCardInfo getDefaultCardInfo(GetDefaultCard getDefaultCard);

}

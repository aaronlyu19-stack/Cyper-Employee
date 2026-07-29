package cn.caijiajia.fundcore.service.fundcore.repay.message;

import cn.caijiajia.bankgateway.common.req.LabelOrderInfoReq;

/**
 * @Description: 回购解析成功后处理
 * @Author: zhanghua
 * @CreateDate: 2020/6/4 10:26 上午
 * @UpdateUser: zhanghua
 * @UpdateDate: 2020/6/4 10:26 上午
 * @UpdateRemark:
 * @Version: 1.0
 */
public interface IBuyBackHandleService {

    void handleBuyBack(String fileBucket, String filePath);

    default void buyBackByLabel(LabelOrderInfoReq labelOrderInfoReq) {
    }
}

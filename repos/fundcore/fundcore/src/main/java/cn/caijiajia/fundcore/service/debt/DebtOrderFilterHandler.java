package cn.caijiajia.fundcore.service.debt;


import java.util.List;

public interface DebtOrderFilterHandler {

    /**
     * 判断当前处理器是否适用于资金包
     */
    boolean supports(List<String> debtAssetIdList, String assetId);

    /**
     * 处理订单过滤逻辑
     * @param context 债转订单过滤上下文
     * @return 如果满足条件返回 true，否则返回 false
     */
    boolean handle(DebtTransferContext context);

    /**
     * 返回当前处理器的执行顺序，数字越小，则越先执行
     */
    default int getOrder() {
        return Integer.MAX_VALUE; // 默认排最后
    }

}

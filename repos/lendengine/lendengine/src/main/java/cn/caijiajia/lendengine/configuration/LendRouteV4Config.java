package cn.caijiajia.lendengine.configuration;

import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.Data;

import java.util.List;

/**
 * @author limingliang
 */
@Data
public class LendRouteV4Config {

    /**
     * 借款路由
     */
    private LendRoute lendRoute;

    /**
     * 营销方案
     */
    private CustomerStrategy customerStrategy;

    /**
     * 风险阻断
     */
    private BizBlock riskBizBlock;

    /**
     * 资方阻断
     */
    private BizBlock bankBizBlock;

    /**
     * 资方阻断
     */
    private BizBlock productBizBlock;

    /**
     * 资金包维度的特征魔方keys
     */
    private List<String> assetFeatureMagicKeys;

    /**
     * 默认路由通过率模型缓存超时时间，单位：秒，小于等于0，则不缓存
     */
    private Long lendRoutePassModelCacheTimeout = -1L;

    /**
     * 路由通过率模型缓存只保存当天
     */
    private Boolean lendRoutePassModelCacheCurrentDay = true;

    public LendRoute fetchLendRoute() {
        if (lendRoute == null) {
            lendRoute = new LendRoute();
        }
        return lendRoute;
    }

    public CustomerStrategy fetchCustomerStrategy() {
        if (customerStrategy == null) {
            customerStrategy = new CustomerStrategy();
        }
        return customerStrategy;
    }

    public BizBlock fetchRiskBizBlock() {
        if (riskBizBlock == null) {
            riskBizBlock = new BizBlock();
        }
        return riskBizBlock;
    }

    public BizBlock fetchBankBizBlock() {
        if (bankBizBlock == null) {
            bankBizBlock = new BizBlock();
        }
        return bankBizBlock;
    }

    public BizBlock fetchProductBizBlock() {
        if (productBizBlock == null) {
            productBizBlock = new BizBlock();
        }
        return productBizBlock;
    }

    public void defaultIfEmpty() {
        fetchLendRoute();
        lendRoute.setCacheEnabled(TradeUtils.nvl(lendRoute.getCacheEnabled(), Boolean.FALSE));
        // 缓存「业务」超时时间，默认 15 分钟
        lendRoute.setCacheBizTimeoutTime(TradeUtils.nvl(lendRoute.getCacheBizTimeoutTime(), 15 * 60));
        // 缓存「Redis」超时时间，默认 30 分钟
        lendRoute.setCacheRedisTimeoutTime(TradeUtils.nvl(lendRoute.getCacheRedisTimeoutTime(), 30 * 60));

        fetchCustomerStrategy();
        customerStrategy.setDowngraded(TradeUtils.nvl(customerStrategy.getDowngraded(), Boolean.FALSE));
        // 超时降级时间，默认 50 秒
        customerStrategy.setDowngradedTime(TradeUtils.nvl(customerStrategy.getDowngradedTime(), 50 * 1000));

        // 是否开启降级到 redis 缓存
        customerStrategy.setRedisDowngraded(TradeUtils.nvl(customerStrategy.getRedisDowngraded(), Boolean.FALSE));
        // 缓存「业务」超时时间，默认 5 分钟
        customerStrategy.setCacheBizTimeoutTime(TradeUtils.nvl(customerStrategy.getCacheBizTimeoutTime(), 5 * 60));
        // 缓存「Redis」超时时间，默认 10 分钟
        customerStrategy.setCacheRedisTimeoutTime(TradeUtils.nvl(customerStrategy.getCacheRedisTimeoutTime(), 10 * 60));

        // 用户最小借款金额，默认 1分钱
        customerStrategy.setMinLendAmount(TradeUtils.nvl(customerStrategy.getMinLendAmount(), 1));

        fetchRiskBizBlock();
        BizBlock.LendMatchForBlock lendMatchForRiskBlock = riskBizBlock.fetchLendMatchForBlock();
        lendMatchForRiskBlock.setFused(TradeUtils.nvl(lendMatchForRiskBlock.getFused(), Boolean.FALSE));
        // 风险阻断「lendMatchV2」超时熔断，默认 5 秒
        lendMatchForRiskBlock.setFusedTimeoutTime(TradeUtils.nvl(lendMatchForRiskBlock.getFusedTimeoutTime(), 5 * 1000));

        BizBlock.LendSubmitForBlock lendSubmitForRiskBlock = riskBizBlock.fetchLendSubmitForBlock();
        lendSubmitForRiskBlock.setFused(TradeUtils.nvl(lendSubmitForRiskBlock.getFused(), Boolean.FALSE));
        // 风险阻断「lendSubmit」超时熔断，默认 5 秒
        lendSubmitForRiskBlock.setFusedTimeoutTime(TradeUtils.nvl(lendSubmitForRiskBlock.getFusedTimeoutTime(), 5 * 1000));

        fetchBankBizBlock();
        BizBlock.LendSubmitForBlock lendSubmitForBankBlock = bankBizBlock.fetchLendSubmitForBlock();
        lendSubmitForBankBlock.setFused(TradeUtils.nvl(lendSubmitForBankBlock.getFused(), Boolean.FALSE));
        // 资方阻断「lendSubmit」超时熔断，默认 5 秒
        lendSubmitForBankBlock.setFusedTimeoutTime(TradeUtils.nvl(lendSubmitForBankBlock.getFusedTimeoutTime(), 5 * 1000));

        fetchProductBizBlock();
        BizBlock.LendSubmitForBlock lendSubmitForProductBlock = productBizBlock.fetchLendSubmitForBlock();
        lendSubmitForProductBlock.setFused(TradeUtils.nvl(lendSubmitForProductBlock.getFused(), Boolean.FALSE));
        // 资方阻断「lendSubmit」超时熔断，默认 5 秒
        lendSubmitForProductBlock.setFusedTimeoutTime(TradeUtils.nvl(lendSubmitForProductBlock.getFusedTimeoutTime(), 5 * 1000));
    }

    @Data
    public static class LendRoute {

        /**
         * 是否开启缓存
         */
        private Boolean cacheEnabled;

        /**
         * 缓存「业务」超时时间（单位：秒）
         */
        private Integer cacheBizTimeoutTime;

        /**
         * 缓存「Redis」超时时间（单位：秒）
         */
        private Integer cacheRedisTimeoutTime;

        /**
         * 获取缓存时等待锁时间(单位：毫秒)
         */
        private Integer cacheGetWaitLockMills = 500;

        /**
         * 获取缓存时加锁的锁持有时间(单位：毫秒)
         */
        private Integer cacheLockLeaseTimeMills = 1200;

    }

    @Data
    public static class CustomerStrategy {

        /**
         * 是否降级，降级时会走redis或配置
         */
        private Boolean downgraded;

        /**
         * 超时降级时间阈值（单位：毫秒）
         */
        private Integer downgradedTime;

        /**
         * 是否降级到redis，降级时会优先走redis
         */
        private Boolean redisDowngraded;

        /**
         * 缓存「业务」超时时间（单位：秒）
         */
        private Integer cacheBizTimeoutTime;

        /**
         * 缓存「Redis」超时时间（单位：秒）
         */
        private Integer cacheRedisTimeoutTime;

        /**
         * 用户最小借款金额（单位：分）
         */
        private Integer minLendAmount;

        public boolean checkMinLendAmount(int lendAmount) {
            return lendAmount >= minLendAmount;
        }
    }

    @Data
    public static class BizBlock {

        /**
         * 借款方案获取
         */
        private LendMatchForBlock lendMatch;

        /**
         * 借款路由
         */
        private LendSubmitForBlock lendSubmit;

        public LendMatchForBlock fetchLendMatchForBlock() {
            if (lendMatch == null) {
                lendMatch = new LendMatchForBlock();
            }
            return lendMatch;
        }

        public LendSubmitForBlock fetchLendSubmitForBlock() {
            if (lendSubmit == null) {
                lendSubmit = new LendSubmitForBlock();
            }
            return lendSubmit;
        }

        @Data
        public static class LendMatchForBlock {
            /**
             * 是否开启超时熔断
             */
            private Boolean fused;
            /**
             * 超时熔断阈值（单位：毫秒）
             */
            private Integer fusedTimeoutTime;

        }

        @Data
        public static class LendSubmitForBlock {
            /**
             * 是否开启超时熔断
             */
            private Boolean fused;
            /**
             * 超时熔断阈值（单位：毫秒）
             */
            private Integer fusedTimeoutTime;

        }
    }

}

package cn.caijiajia.fundcore.service.gateway.fundgw.factory;


import cn.caijiajia.fundcore.bo.fundgw.FundGwBo;
import cn.caijiajia.fundcore.bo.fundgw.FundGwConfigBo;

/**
 * 该接口定义了用于匹配资金网关配置的处理工厂规范。
 * 实现该接口的类需要提供获取匹配的资金网关配置以及判断是否支持特定资金网关业务对象的功能。
 *
 * @author 黄士民
 * @date 2025/6/7 10:25
 */
public interface IFundGwMatchFundGwConfigHandlerFactory {

    /**
     * 根据传入的资金网关业务对象获取匹配的资金网关配置。
     *
     * @param fundGwBo 资金网关业务对象，包含资金网关相关的业务信息
     * @return 匹配的资金网关配置对象，如果没有匹配的配置则可能返回 null
     */
    FundGwConfigBo getMatchFundGwConfig(FundGwBo fundGwBo);

    /**
     * 判断当前处理工厂是否支持传入的资金网关业务对象。
     *
     * @param fundGwBo 资金网关业务对象，包含资金网关相关的业务信息
     * @return 如果支持则返回 true，否则返回 false
     */
    boolean support(FundGwBo fundGwBo);
}

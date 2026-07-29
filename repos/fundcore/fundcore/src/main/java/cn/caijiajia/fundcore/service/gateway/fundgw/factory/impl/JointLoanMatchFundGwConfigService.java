package cn.caijiajia.fundcore.service.gateway.fundgw.factory.impl;

import cn.caijiajia.fundcore.bo.fundgw.FundGwBo;
import cn.caijiajia.fundcore.bo.fundgw.FundGwConfigBo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.factory.AbsFundGwMatchFundGwConfigHandler;
import org.springframework.stereotype.Service;

/**
 * 联合贷款资金网关配置匹配服务类，继承自 AbsFundGwMatchFundGwConfigHandler 抽象类，
 * 用于处理联合贷款场景下的资金网关配置匹配逻辑。
 *
 * @author 黄士民
 * @date 2025/6/7 10:40
 */
@Service
public class JointLoanMatchFundGwConfigService extends AbsFundGwMatchFundGwConfigHandler {

    /**
     * 根据传入的资金网关业务对象获取匹配的资金网关配置。
     * 该方法会根据业务类型对资金网关业务对象的业务类型进行转换，
     * 然后调用父类的 getFundGwConfig 方法获取对应的资金网关配置。
     *
     * @param fundGwBo 资金网关业务对象，包含联合贷款相关业务信息
     * @return 匹配的资金网关配置对象，如果业务类型不支持则抛出异常
     */
    @Override
    public FundGwConfigBo getMatchFundGwConfig(FundGwBo fundGwBo) {
        // 根据业务类型进行转换
        switch (fundGwBo.getBusinessType()) {
            case CREDIT_APPLY:
                // 将授信申请业务类型转换为联合贷款授信申请业务类型
                fundGwBo.setBusinessType(TransCodeEnum.JOINT_LOAN_CREDIT_APPLY);
                break;
            case CREDIT_QUERY:
                // 将授信查询业务类型转换为联合贷款授信查询业务类型
                fundGwBo.setBusinessType(TransCodeEnum.JOINT_LOAN_CREDIT_QUERY);
                break;
            case QUOTA_HANDLE:
                // 将额度处理业务类型转换为联合贷款放款申请业务类型
                fundGwBo.setBusinessType(TransCodeEnum.JOINT_LOAN_LEND_APPLY);
                break;
            case LEND_QUERY:
                // 将放款查询业务类型转换为联合贷款放款查询业务类型
                fundGwBo.setBusinessType(TransCodeEnum.JOINT_LOAN_LEND_QUERY);
                break;
            case REPAY_APPLY:
                // 将还款申请业务类型转换为联合贷款还款申请业务类型
                fundGwBo.setBusinessType(TransCodeEnum.JOINT_LOAN_REPAY_APPLY);
                break;
            case REPAY_QUERY:
                // 将还款查询业务类型转换为联合贷款还款查询业务类型
                fundGwBo.setBusinessType(TransCodeEnum.JOINT_LOAN_REPAY_QUERY);
                break;
            default:
                // 若业务类型不支持，抛出运行时异常
                throw new RuntimeException("不支持的业务类型");
        }

        // 调用父类方法，根据联合贷款当前银行和转换后的业务类型获取资金网关配置
        return getFundGwConfig(fundGwBo.getJointLoanCurBank(), fundGwBo.getBusinessType());
    }

    /**
     * 判断当前服务是否支持传入的资金网关业务对象。
     * 若资金网关业务对象为联合贷款业务，则返回 true，否则返回 false。
     *
     * @param fundGwBo 资金网关业务对象
     * @return 若为联合贷款业务返回 true，否则返回 false
     */
    @Override
    public boolean support(FundGwBo fundGwBo) {
        // 判断是否为联合贷款业务
        return fundGwBo.isJointLoan();
    }
}
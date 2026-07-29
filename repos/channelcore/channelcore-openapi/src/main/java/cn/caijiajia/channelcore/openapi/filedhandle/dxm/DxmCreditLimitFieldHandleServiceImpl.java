package cn.caijiajia.channelcore.openapi.filedhandle.dxm;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.CreditLimitFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.constants.enums.RiskAccountStatus;
import cn.caijiajia.channelcore.utils.NumberUtil;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * <pre>
 * 小赢快贷额度结果查询字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service
public class DxmCreditLimitFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.CREDIT_LIMIT.name();
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }

    /**
     * 额度状态映射
     * 1-正常
     * 2-失效
     *
     * @param handleVo
     * @return
     */
    public Integer statusConvert(CreditLimitFieldHandleVo handleVo) {
        if (RiskAccountStatus.INACTIVE.name().equals(handleVo.getAccountStatus())) {
            return 2;
        } else {
            return 1;
        }
    }

    /**
     * 日利率（万分比）
     * @return
     */
    public String interestRate(CreditLimitFieldHandleVo handleVo){
        if(Objects.isNull(handleVo.getAnnualFeeRate())){
            return "0.00";
        }

        return NumberUtil.divide(NumberUtil.multiply(handleVo.getAnnualFeeRate(),10000),360,2).toString();
    }

}

package cn.caijiajia.channelcore.openapi.filedhandle.dxm;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.LendAuditStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmLendStatus;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmLoanAuditStatus;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmRejectCode;
import cn.caijiajia.channelcore.service.common.credit.ICreditLimitService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2023/6/13 16:51
 */
@Service
public class DxmLendFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Resource
    private ICreditLimitService creditLimitService;
    @Autowired
    private ILendBasicService lendBasicService;
    @Autowired
    private Configs configs;
    @Resource
    private ICreditQueryService creditQueryService;

    @Override
    public String getHandleType() {
         return FiledHandleTypeEnum.DXM_LEND.name();
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }

    public Integer loanAuditStatusConvert(LendFieldHandleVo lendFieldHandleVo){
        if(StringUtils.isBlank(lendFieldHandleVo.getAuditStatus())){
            if(StringUtils.isNotBlank(lendFieldHandleVo.getLoanStatus()) &&
                    LendOrderStatusEnum.SUBMIT_FAIL.name().equals(lendFieldHandleVo.getLoanStatus())){
                return DxmLoanAuditStatus.REJECT.getCode();
            }else{
                return DxmLoanAuditStatus.AUDITING.getCode();
            }
        }

        if(LendAuditStatusEnum.AUDITED.getCode().equals(lendFieldHandleVo.getAuditStatus())){
            return DxmLoanAuditStatus.AUDITED.getCode();
        }else if(LendAuditStatusEnum.REJECTED.getCode().equals(lendFieldHandleVo.getAuditStatus())){
            return DxmLoanAuditStatus.REJECT.getCode();
        }else{
            return DxmLoanAuditStatus.AUDITING.getCode();
        }

    }

    /**
     * 将借款状态转换为自定义的借款状态码
     *
     * @param lendFieldHandleVo 包含借款状态信息的处理对象
     * @return 自定义借款状态码
     */
    public Integer lendStatusConvert(LendFieldHandleVo lendFieldHandleVo){
        LendOrderStatusEnum lendOrderStatusEnum = LendOrderStatusEnum.valueOf(lendFieldHandleVo.getLoanStatus());
        switch (lendOrderStatusEnum) {
            case CREATED:
                return DxmLendStatus.INIT.getCode();
            case PROCESSING:
                return DxmLendStatus.LENDING.getCode();
            case SUBMIT_FAIL:
                return DxmLendStatus.INIT.getCode();
            case LEND_FAIL:
                if(StringUtils.isNotBlank(lendFieldHandleVo.getMessage())
                        && Constants.FAIL_MSG_REMITTANCE.equals(lendFieldHandleVo.getMessage())){
                    //度小满退汇返回4-退票
                    return DxmLendStatus.CANCEL.getCode();
                }
                return DxmLendStatus.FAIL.getCode();
            default:
                return DxmLendStatus.SUCCESS.getCode();
        }
    }

    /**
     * 查询用户的可用贷款额度。
     *
     * @param lendFieldHandleVo 包含用户ID和渠道信息的贷款字段处理实体
     * @return 如果查询成功，返回用户的最大可用贷款额度；如果查询失败或用户无额度，返回0
     */
    public Integer availableLimit(LendFieldHandleVo lendFieldHandleVo){
        // 通过用户的ID和渠道信息查询用户的信用额度
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(lendFieldHandleVo.getUid(), lendFieldHandleVo.getChannel());
        // 如果查询结果为空，则认为用户无可用额度，返回0
        if(Objects.isNull(queryCreditResponse)){
            return 0;
        }
        // 返回查询到的用户最大可用额度
        return queryCreditResponse.getMaxAmount();
    }

    public String reasonCode(LendFieldHandleVo lendFieldHandleVo){
        LendOrderStatusEnum lendOrderStatusEnum = LendOrderStatusEnum.valueOf(lendFieldHandleVo.getLoanStatus());
        if(LendOrderStatusEnum.SUBMIT_FAIL.equals(lendOrderStatusEnum) || LendOrderStatusEnum.LEND_FAIL.equals(lendOrderStatusEnum)){
            return DxmRejectCode.R0017.getCode();
        }
        return null;
    }

    public Integer repayDay(LendFieldHandleVo lendFieldHandleVo){
        if(Objects.isNull(lendFieldHandleVo.getRepaymentDate())){
            return null;
        }
       return lendFieldHandleVo.getRepaymentDate().getDate();
    }

    public String sessionId(LendFieldHandleVo lendFieldHandleVo){
        LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel(lendFieldHandleVo.getSerial(), lendFieldHandleVo.getChannel());
        if(Objects.nonNull(lendOrderExt) && StringUtils.isNotBlank(lendOrderExt.getExtInfo())){
           return (String) JSONPath.read(lendOrderExt.getExtInfo(),"$.sessionId");
        }
        return null;
    }

    /**
     * 日利率（万分比）
     * @return
     */
    public String interestRate(LendFieldHandleVo lendFieldHandleVo){
        if(!LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendFieldHandleVo.getLoanStatus()) ||
                Objects.isNull(lendFieldHandleVo.getAnnualFeeRate())){
            return "0.00";
        }

        return NumberUtil.divide(NumberUtil.multiply(lendFieldHandleVo.getAnnualFeeRate(),100),360,2).toString();
    }

    /**
     * 放款资方名称
     * @param lendFieldHandleVo
     * @return
     */
    public String assetBankName(LendFieldHandleVo lendFieldHandleVo){
        if(StringUtils.isBlank(lendFieldHandleVo.getAssetBank())){
            return null;
        }
        Map<String, String> assetBankNameConfigMap = configs.getAssetBankNameConfigMap();
        if(assetBankNameConfigMap.containsKey(lendFieldHandleVo.getAssetBank())){
            return assetBankNameConfigMap.get(lendFieldHandleVo.getAssetBank());
        }
        return CommonConsts.ASSET_BANK_DEFAULT_NAME;
    }

    /**
     * 是否权益试算
     * @param lendFieldHandleVo 放款字段处理对象
     * @return  支持权益返回Indicator.Y，否则返回Indicator.N
     */
    public Indicator channelSupportEquityLendConvert(LendFieldHandleVo lendFieldHandleVo){
        if (1 == lendFieldHandleVo.getUsePrime()){
            return Indicator.Y;
        }
        return Indicator.N;
    }
}

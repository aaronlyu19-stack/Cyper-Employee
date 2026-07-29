package cn.caijiajia.channelcore.openapi.filedhandle.dxm;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.QueryCreditFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmCreditStatus;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmRejectCode;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.Optional;

/**
 * <pre>
 * 小赢快贷授信结果查询字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service
public class DxmQueryCreditFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.QUERY_CREDIT.name();
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }

    /**
     * 授信审核结果映射
     *
     * @param handleVo
     * @return
     */
    public Integer statusConvert(QueryCreditFieldHandleVo handleVo) {
        String result = handleVo.getResult();
        if (RespChannelCoreCode.STATUS_S.getCode().equals(result)) {
            return DxmCreditStatus.PASS.getCode();
        }
        if (RespChannelCoreCode.STATUS_P.getCode().equals(result)) {
            return DxmCreditStatus.AUDITING.getCode();
        }
        return DxmCreditStatus.REFUSE.getCode();
    }


    public String reasonCodeConvert(QueryCreditFieldHandleVo handleVo) {
        String result = handleVo.getResult();
        if (RespChannelCoreCode.STATUS_F.getCode().equals(result)) {
            return DxmRejectCode.R0017.getCode();
        }
        return null;
    }

    /**
     * 拒绝原因映射
     *
     * @param handleVo
     * @return
     */
    public String refuseReasonConvert(QueryCreditFieldHandleVo handleVo) {
        String result = handleVo.getResult();
        if (RespChannelCoreCode.STATUS_F.getCode().equals(result)) {
            String refuseReason = handleVo.getReasonMsg();
            final String applyNo = handleVo.getApplyNo();
            final String requestChannel = ParameterThreadLocal.getRequestChannel();
            if (StringUtils.isNoneBlank(applyNo, requestChannel)) {
                UserApply ua = userApplyWrapMapper.getUserApplyBySerial(applyNo, requestChannel);
                refuseReason = Optional.ofNullable(ua).map(UserApply::getMessage).orElse(handleVo.getReasonMsg());
            }
            return StringUtils.defaultIfBlank(refuseReason, DxmCreditStatus.REFUSE.getMsg());
        }
        return null;
    }

    /**
     * 日利率（万分比）
     * @return
     */
    public String interestRate(QueryCreditFieldHandleVo handleVo){
        if(Objects.isNull(handleVo.getDayFeeRate())){
            return "0.00";
        }
        return BigDecimal.valueOf(handleVo.getDayFeeRate())
                .multiply(new BigDecimal(10000))
                .setScale(2, RoundingMode.HALF_UP)
                .toString();
    }
}

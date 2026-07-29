package cn.caijiajia.channelcore.openapi.filedhandle.dxm;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.CreditApplyFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmCareerType;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmEducation;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmMarriage;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmMonthlyIncomeLever;
import cn.caijiajia.channelcore.utils.DateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * <pre>
 * 小赢快贷授信申请字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service
public class DxmCreditApplyFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.CREDIT_APPLY.name();
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }

    /**
     * 从身份证ocr中获取性别
     *
     * @param handleVo
     * @return
     */
    public String sexConvert(CreditApplyFieldHandleVo handleVo) {
        return "2".equals(handleVo.getGender()) ? "女" : "男";
    }

    /**
     * 月收入
     *
     * @param handleVo
     * @return
     */
    public String monthlyIncomeConvert(CreditApplyFieldHandleVo handleVo) {
        final String monthlyIncome = handleVo.getMonthlyIncome();
        if (StringUtils.isNotBlank(monthlyIncome)) {
            return Optional.ofNullable(DxmMonthlyIncomeLever.valueFrom(monthlyIncome)).map(DxmMonthlyIncomeLever::getDesc).orElse(null);
        }
        return null;
    }

    /**
     * 工作类型
     *
     * @param handleVo
     * @return
     */
    public String workTypeConvert(CreditApplyFieldHandleVo handleVo) {
        final String workType = handleVo.getWorkType();
        if (StringUtils.isNotBlank(workType)) {
            return DxmCareerType.valueFrom(workType).getWorkTyp();
        }
        return null;
    }


    /**
     * 学历
     *
     * @param handleVo
     * @return
     */
    public String educationConvert(CreditApplyFieldHandleVo handleVo) {
        final String education = handleVo.getEducation();
        if (StringUtils.isNotBlank(education)) {
            return DxmEducation.valueFrom(education).getEducationEnum().getDesc();
        }
        return null;
    }


    /**
     * 婚姻
     *
     * @param handleVo
     * @return
     */
    public String marriageConvert(CreditApplyFieldHandleVo handleVo) {
        final String marriage = handleVo.getMarriage();
        if (StringUtils.isNotBlank(marriage)) {
            return DxmMarriage.valueFrom(marriage).getApplyMarriageEnum().getDesc();
        }
        return null;
    }

    /**
     * 从身份证ocr中获取身份证有效期
     *
     * @param handleVo
     * @return
     */
    public String validDateConvert(CreditApplyFieldHandleVo handleVo) {

        if (StringUtils.isNotBlank(handleVo.getStartDate()) && StringUtils.isNotBlank(handleVo.getEndDate())) {
            return DateUtil.convert2Str(DateUtil.conver2Date(handleVo.getStartDate()), DateUtil.THIRD_DATE_FORMAT)
                    + " - " +
                    (handleVo.getEndDate().contains(DateUtil.LONG_TERM_DESC) ?
                            DateUtil.LONG_TERM_FORMAT_VALUE :
                            DateUtil.convert2Str(DateUtil.conver2Date(handleVo.getEndDate()), DateUtil.THIRD_DATE_FORMAT));
        }
        return null;
    }


    /**
     * 设备信息
     *
     * @param handleVo
     * @return
     */
    public String osTypeConvert(CreditApplyFieldHandleVo handleVo) {
        if (StringUtils.isNotBlank(handleVo.getDeviceDetail())) {
            String[] split = handleVo.getDeviceDetail().split("-");
            if(split.length>=3){
                return split[2];
            }
        }
        return null;
    }


}

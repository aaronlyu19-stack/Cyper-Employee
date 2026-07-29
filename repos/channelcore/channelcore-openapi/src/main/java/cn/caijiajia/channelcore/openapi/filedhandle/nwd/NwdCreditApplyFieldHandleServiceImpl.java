package cn.caijiajia.channelcore.openapi.filedhandle.nwd;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.CreditApplyFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.constant.nwd.*;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcore.utils.DateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * <pre>
 * 你我贷授信申请字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service("nwdCreditApplyFieldHandleServiceImpl")
public class NwdCreditApplyFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.CREDIT_APPLY.name();
    }

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }


    /**
     * 身份证有效期转换
     * 1. 处理长期
     *
     * @param handleVo handleVo
     * @return 身份证有效期
     */
    public String validDateConvert(CreditApplyFieldHandleVo handleVo) {
        final String idCardValidDate = handleVo.getValidDate();
        PreconditionUtil.checkArgument(StringUtils.isNotEmpty(idCardValidDate), () -> new ParamCheckException("idcardValidity不能为空"));
        if (idCardValidDate.contains(DateUtil.LONG_TERM_DESC)) {
            return idCardValidDate.replaceAll(DateUtil.LONG_TERM_DESC, DateUtil.LONG_TERM_FORMAT_VALUE);
        }
        return idCardValidDate;
    }

    /**
     * 月收入
     *
     * @param handleVo handleVo
     * @return 月收入
     */
    public String monthlyIncomeConvert(CreditApplyFieldHandleVo handleVo) {
        final String monthlyIncome = handleVo.getMonthlyIncome();
        PreconditionUtil.checkArgument(StringUtils.isNotEmpty(monthlyIncome), () -> new ParamCheckException("income不能为空"));
        return Optional.ofNullable(NwdMonthlyIncomeLever.valueFrom(monthlyIncome)).map(NwdMonthlyIncomeLever::getDesc).orElse(null);
    }

    /**
     * 工作类型
     *
     * @param handleVo handleVo
     * @return 工作类型
     */
    public String workTypeConvert(CreditApplyFieldHandleVo handleVo) {
        final String workType = handleVo.getWorkType();
        PreconditionUtil.checkArgument(StringUtils.isNotEmpty(workType), () -> new ParamCheckException("industry不能为空"));
        return NwdWorkType.valueFrom(workType).getWorkTyp();
    }

    /**
     * 学历
     *
     * @param handleVo handleVo
     * @return 学历
     */
    public String educationConvert(CreditApplyFieldHandleVo handleVo) {
        final String education = handleVo.getEducation();
        PreconditionUtil.checkArgument(StringUtils.isNotEmpty(education), () -> new ParamCheckException("education不能为空"));
        return NwdEducation.valueFrom(education).getEducationEnum().name();
    }

    /**
     * 婚姻
     *
     * @param handleVo handleVo
     * @return 婚姻
     */
    public String marriageConvert(CreditApplyFieldHandleVo handleVo) {
        final String marriage = handleVo.getMarriage();
        PreconditionUtil.checkArgument(StringUtils.isNotEmpty(marriage), () -> new ParamCheckException("maritalStatus不能为空"));
        return NwdMarriage.valueFrom(marriage).getApplyMarriageEnum().name();
    }

    /**
     * 联系人关系
     *
     * @param handleVo handleVo
     * @return 联系人关系
     */
    public String contactRelConvert(CreditApplyFieldHandleVo handleVo) {
        final String contactRel = handleVo.getContactRel();
        PreconditionUtil.checkArgument(StringUtils.isNotEmpty(contactRel), () -> new ParamCheckException("relationship不能为空"));
        return NwdRelationShip.relationShipConvert(contactRel).name();
    }

    /**
     * 身份证号MD5值作为外部用户ID
     *
     * @param handleVo handleVo
     * @return 身份证号MD5值
     */
    public String userIdConvert(CreditApplyFieldHandleVo handleVo) {
        final String identityNo = handleVo.getIdentityNo();
        PreconditionUtil.checkArgument(StringUtils.isNotEmpty(identityNo), () -> new ParamCheckException("idCardNumber不能为空"));
        return MD5Util.md5Hex(identityNo);
    }

}

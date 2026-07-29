package cn.caijiajia.channelcore.openapi.filedhandle.xykd;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.CreditApplyFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.constant.xykd.*;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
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
@Service("xykdCreditApplyFieldHandleServiceImpl")
public class CreditApplyFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.CREDIT_APPLY.name();
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }

    /**
     * 从身份证ocr中获取性别
     *
     * @param handleVo
     * @return
     */
    public String sexConvert(CreditApplyFieldHandleVo handleVo) {
        final String identityInfo = handleVo.getIdentityInfo();
        if (StringUtils.isNotBlank(identityInfo) && JSONUtil.isJson(identityInfo)) {
            return JSON.parseObject(identityInfo).getString("gender");
        }
        return null;
    }

    /**
     * 从身份证ocr中获取生日
     *
     * @param handleVo
     * @return
     */
    public String birthdayConvert(CreditApplyFieldHandleVo handleVo) {
        final String identityInfo = handleVo.getIdentityInfo();
        if (StringUtils.isNotBlank(identityInfo) && JSONUtil.isJson(identityInfo)) {
            return JSON.parseObject(identityInfo).getString("birthday");
        }
        return null;
    }

    /**
     * 从身份证ocr中获取地址
     *
     * @param handleVo
     * @return
     */
    public String addressConvert(CreditApplyFieldHandleVo handleVo) {
        final String identityInfo = handleVo.getIdentityInfo();
        if (StringUtils.isNotBlank(identityInfo) && JSONUtil.isJson(identityInfo)) {
            return JSON.parseObject(identityInfo).getString("address");
        }
        return null;
    }

    /**
     * 从身份证ocr中获取民族
     *
     * @param handleVo
     * @return
     */
    public String nationConvert(CreditApplyFieldHandleVo handleVo) {
        final String identityInfo = handleVo.getIdentityInfo();
        if (StringUtils.isNotBlank(identityInfo) && JSONUtil.isJson(identityInfo)) {
            return JSON.parseObject(identityInfo).getString("race");
        }
        return null;
    }

    /**
     * 从身份证ocr中获取签发机构
     *
     * @param handleVo
     * @return
     */
    public String issueGroupConvert(CreditApplyFieldHandleVo handleVo) {
        final String identityInfo = handleVo.getIdentityInfo();
        if (StringUtils.isNotBlank(identityInfo) && JSONUtil.isJson(identityInfo)) {
            return JSON.parseObject(identityInfo).getString("issued_by");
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
        final String identityInfo = handleVo.getIdentityInfo();
        if (StringUtils.isNotBlank(identityInfo) && JSONUtil.isJson(identityInfo)) {
            String validDate = JSON.parseObject(identityInfo).getString("valid_date");
            if (StringUtils.isNotBlank(validDate) && validDate.contains(DateUtil.LONG_TERM_DESC)) {
                validDate = validDate.replaceAll(DateUtil.LONG_TERM_DESC, DateUtil.LONG_TERM_FORMAT_VALUE);
            }
            return validDate;
        }
        return null;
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
            return Optional.ofNullable(MonthlyIncomeLever.valueFrom(monthlyIncome)).map(MonthlyIncomeLever::getDesc).orElse(null);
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
            return Nature.valueFrom(workType).getWorkTyp();
        }
        return Nature.OTHER.getWorkTyp();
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
            return Education.valueFrom(education).getEducationEnum().name();
        }
        return Education.JUNIOR_SCHOOL.name();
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
            return Marriage.valueFrom(marriage).getApplyMarriageEnum().name();
        }
        return Marriage.OTHERS.name();
    }

    /**
     * 联系人关系
     *
     * @param handleVo 映射关系对象
     * @return 联系人关系
     */
    public String contactRelConvert(CreditApplyFieldHandleVo handleVo) {
        final String contactRel = handleVo.getContactRel();
        return RelationShip.valueFrom(contactRel).name();
    }

    /**
     * 省
     *
     * @param handleVo
     * @return
     */
    public String provinceConvert(CreditApplyFieldHandleVo handleVo) {
        final String addressInfo = handleVo.getAddressInfo();
        if (StringUtils.isNotBlank(addressInfo)) {
            final String[] split = addressInfo.split("\\|");
            if (split.length > 0) {
                return split[0];
            }
        }
        return null;
    }

    /**
     * 市
     *
     * @param handleVo
     * @return
     */
    public String cityConvert(CreditApplyFieldHandleVo handleVo) {
        final String addressInfo = handleVo.getAddressInfo();
        if (StringUtils.isNotBlank(addressInfo)) {
            final String[] split = addressInfo.split("\\|");
            if (split.length > 1) {
                return split[1];
            }
        }
        return null;
    }

    /**
     * 区
     *
     * @param handleVo
     * @return
     */
    public String countryConvert(CreditApplyFieldHandleVo handleVo) {
        final String addressInfo = handleVo.getAddressInfo();
        if (StringUtils.isNotBlank(addressInfo)) {
            final String[] split = addressInfo.split("\\|");
            if (split.length > 2) {
                return split[2];
            }
        }
        return null;
    }


}

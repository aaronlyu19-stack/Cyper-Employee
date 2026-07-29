package cn.caijiajia.channelcore.openapi.filedhandle.htjr;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.CreditApplyFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmMarriage;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrCareerType;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrCreditContractState;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrEducation;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <pre>
 * 小赢快贷授信申请字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service
public class HtjrCreditApplyFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.CREDIT_APPLY.name();
    }

    @Override
    public String channel() {
        return SystemConstant.HTJR_ROUTENAME;
    }

    @Resource
    private ConfigsUtil configsUtil;

    @Autowired
    private BlockCodeFeignClient blockCodeFeignClient;

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    /**
     * 从身份证ocr中获取性别
     *
     * @param handleVo handleVo
     * @return 性别
     */
    public String sexConvert(CreditApplyFieldHandleVo handleVo) {
        return handleVo.getGender();
    }

    /**
     * 获取授信申请编号
     *
     * @param handleVo  handleVo
     * @return applyNo
     */
    public String getApplyNoFromUserId(CreditApplyFieldHandleVo handleVo) {
        UserApply ua = userApplyWrapMapper.getUserApplyPassByCuid(handleVo.getUserId(), channel());
        PreconditionUtil.checkArgument(ua != null, () -> new ParamCheckException("用户未授信"));
        return ua.getSerial();
    }

    /**
     * 月收入
     *
     * @param handleVo handleVo
     * @return monthlyIncome
     */
    public String monthlyIncomeConvert(CreditApplyFieldHandleVo handleVo) {
        return handleVo.getMonthlyIncome();
    }

    /**
     * 工作类型
     *
     * @param handleVo  handleVo
     * @return workType
     */
    public String workTypeConvert(CreditApplyFieldHandleVo handleVo) {
        final String workType = handleVo.getWorkType();
        if (StringUtils.isNotBlank(workType)) {
            return HtjrCareerType.valueFrom(workType).getWorkTyp();
        }
        return null;
    }


    /**
     * 学历
     *
     * @param handleVo handleVo
     * @return education
     */
    public String educationConvert(CreditApplyFieldHandleVo handleVo) {
        final String education = handleVo.getEducation();
        if (StringUtils.isNotBlank(education)) {
            return HtjrEducation.valueFrom(education).getEducationEnum().name();
        }
        return null;
    }


    /**
     * 婚姻
     *
     * @param handleVo handleVo
     * @return marriage
     */
    public String marriageConvert(CreditApplyFieldHandleVo handleVo) {
        final String marriage = handleVo.getMarriage();
        if (StringUtils.isNotBlank(marriage)) {
            return DxmMarriage.valueFrom(marriage).getApplyMarriageEnum().name();
        }
        return null;
    }

    /**
     * 从身份证ocr中获取身份证有效期
     *
     * @param handleVo handleVo
     * @return validDate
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
     * @param handleVo handleVo
     * @return deviceType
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


    /**
     * 是否可提前还款
     *
     * @param handleVo handleVo
     * @return string handleVo
     */
    public String supportEarlyRepay(CreditApplyFieldHandleVo handleVo) {
        final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel());
        Boolean earlyRepay = channelConfig.getRepayConfig().getEarlyRepay();
        return earlyRepay ? Indicator.Y.name() : Indicator.N.name();

    }


    /**
     * 根据账户状态确定信用状态。
     *
     * @param handleVo 包含账户状态、用户ID和业务类型的处理对象。
     * @return 返回信用合同的状态，可能的返回值包括"ACTIVE"（活跃）、"EXPIRED"（过期）和"FROZEN"（冻结）。
     */
    public String creditStatus(CreditApplyFieldHandleVo handleVo) {
        // 判断账户状态为活跃
        if ("ACTIVE".equals(handleVo.getAccountStatus())) {
            // 查询管制码列表以判断是否冻结
            List<BlockCodeQueryResp> blockCodeQueryResps = blockCodeFeignClient.listBlockCodes(handleVo.getUid(), null, null);
            // 如果存在管制码，表示账户被冻结
            if (CollectionUtils.isNotEmpty(blockCodeQueryResps)) {
                return HtjrCreditContractState.FREEZE.name();
            }
            // 无管制码，账户为活跃状态
            return HtjrCreditContractState.ACTIVE.name();
        } else if ("INACTIVE".equals(handleVo.getAccountStatus())) {
            // 账户状态为非活跃（过期）
            return HtjrCreditContractState.EXPIRED.name();
        } else if ("FROZEN".equals(handleVo.getAccountStatus())) {
            // 账户状态为冻结
            return HtjrCreditContractState.FREEZE.name();
        }
        return null;
    }

}

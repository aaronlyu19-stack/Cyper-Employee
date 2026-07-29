package cn.caijiajia.channelcore.openapi.service.htjr;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.ParamConfigChannel;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.credit.IBeforeLendSubmitService;
import cn.caijiajia.channelcore.service.common.delegator.FeatureQueryService;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;


/**
 * <pre>
 * 360数科智信借款提交前置
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/3/30
 */
@Service
@Slf4j
public class HtjrBeforeLendSubmitServiceImpl implements IBeforeLendSubmitService {

    private static final String UID = "uid";
    private static final String R_PERSONAS_R_IDCARD_END_DATE_V3 = "r_personas_r_idcard_end_date_v3";
    private static final String MAGIC_QUERY_DEFAULT = "D#999";

    @Autowired
    private FeatureQueryService featureQueryService;

    @Autowired
    private LendTrackingService lendTrackingService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.HTJR_ROUTENAME;
    }

    /**
     * 在借出操作提交之前进行身份证有效期校验。
     * 此方法旨在检查用户的身份证是否过期，如果过期，则阻止借出操作的进行。
     *
     * @param lendParams 借出参数对象，包含用户的UID和借出序列号等信息。
     * @return 总是返回true，表示校验通过，可以继续进行借出操作。
     * @throws ServiceException 如果身份证过期，则抛出此异常，阻止借出操作。
     */
    @Override
    public Boolean beforeLendSubmit(LendParams lendParams) {
        //检查是否需要更新身份证有效期
        lendTrackingService.tracking(lendParams, this::verifyIdCard,
                LendBizActionCode.TRADE_APILEND_LEND_SUPPLEMENT,
                lendParams.getUid(), lendParams.getChannel(),lendParams.getLoanLifeToken());
        // 身份证有效，返回true，允许借出操作继续
        return true;
    }


    private void verifyIdCard(LendParams lendParams) {
        // 检查是否需要更新身份证有效期
        if (BooleanUtils.isTrue(needUpdateIdCardEndDate(lendParams.getUid()))) {
            // 如果身份证过期，记录错误日志并抛出异常
            log.error("借款serial:{},uid:{},身份证过期", lendParams.getSerial(), lendParams.getUid());
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "身份证过期");
        }
    }


    /**
     * 是否需要更新身份证有效期
     *
     * @param uid uid
     * @return boulean
     */
    public Boolean needUpdateIdCardEndDate(String uid) {
        String idCardEndDate = getValueByFeatureKey(uid);
        boolean needUpdate = true;

        List<String> longTermList = Lists.newArrayList(DateUtil.LONG_TERM_DESC, DateUtil.LONG_TERM_VALUE, DateUtil.LONG_TERM_FORMAT_VALUE);

        // 身份证有效期为空或魔方默认值则更新
        if (StringUtils.isNotBlank(idCardEndDate) && !MAGIC_QUERY_DEFAULT.equals(idCardEndDate)) {
            // 长期有效不更新
            if (longTermList.contains(idCardEndDate)) {
                needUpdate = false;
            } else {
                // 过期则更新
                Date date = DateUtil.fromStr(idCardEndDate, DateUtil.NYR);
                needUpdate = date.before(new Date());
            }
        }

        return needUpdate;
    }

    /**
     * 获取魔方输入项 身份证截止日期
     *
     * @param uid
     * @return 魔方输入项
     */
    private String getValueByFeatureKey(String uid) {
        return featureQueryService.featureQuery(uid, ParamConfigChannel.HTJR.getChannel(), R_PERSONAS_R_IDCARD_END_DATE_V3);
    }
}

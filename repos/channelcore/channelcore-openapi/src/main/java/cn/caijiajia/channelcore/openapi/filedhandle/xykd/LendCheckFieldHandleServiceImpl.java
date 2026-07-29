package cn.caijiajia.channelcore.openapi.filedhandle.xykd;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.LendCheckFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.enums.RejectReasonEnum;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.hutool.core.util.ObjectUtil;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

/**
 * <pre>
 * 小赢快贷交易鉴权字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service("xykdLendCheckFieldHandleServiceImpl")
public class LendCheckFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Autowired
    private IUserService userServiceImpl;
    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.LEND_CHECK.name();
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }

    /**
     * 用户ID
     *
     * @param handleVo
     * @return
     */
    public String uidConvert(LendCheckFieldHandleVo handleVo) {
        final String userId = handleVo.getUserId();
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(userId), () -> new ParamCheckException("xyUserId不能为空"));
        UserInfo userInfo = userServiceImpl.queryByCuidAndChannel(userId, HttpReqContextLocal.getChannel());
        PreconditionUtil.checkArgument(userInfo != null, () -> new ParamCheckException("xyUserId非法"));
        return userInfo.getUid();
    }

    /**
     * 验证状态
     *
     * @param handleVo
     * @return
     */
    public String resultConvert(LendCheckFieldHandleVo handleVo) {
        final Boolean canLoan = handleVo.getCanLoan();
        return Boolean.TRUE.equals(canLoan) ? "VERIFY" : "REFUSE";
    }

    /**
     * 待验证列表项
     *
     * @param handleVo
     * @return
     */
    public List<String> verifyListConvert(LendCheckFieldHandleVo handleVo) {
        final Boolean canLoan = handleVo.getCanLoan();
        if (Boolean.TRUE.equals(canLoan)) {
            final String userId = handleVo.getUserId();
            final String channel = ParameterThreadLocal.getRequestChannel();
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(userId), () -> new ParamCheckException("xyUserId不能为空"));
            final String bankCardId = handleVo.getBankCardId();
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(bankCardId), () -> new ParamCheckException("bankCardId不能为空"));
            final BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardId(userId, channel, bankCardId);
            PreconditionUtil.checkArgument(ObjectUtil.isNotEmpty(bindCard), () -> new ParamCheckException("bankCardId非法"));
            // 获取用户最新试算记录获取资方
            LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(userId, channel);
            PreconditionUtil.checkArgument(lendTrailLog != null && lendTrailLog.getCuid().equals(userId), () -> new ParamCheckException("xyUserId非法"));
            final BindCard bindCard1 = bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(userId, channel, bindCard.getBankCardNo(), lendTrailLog.getBank());
            if (bindCard1 == null || StringUtils.equals(CardSignStatusEnum.N.name(), bindCard1.getSignStatus())) {
                return Lists.newArrayList("SMS");
            }
        }
        return null;
    }

    /**
     * 不允许借款原因
     *
     * @param handleVo
     * @return
     */
    public String refuseMsgConvert(LendCheckFieldHandleVo handleVo) {
        final Boolean canLoan = handleVo.getCanLoan();
        return Boolean.TRUE.equals(canLoan) ? null : Optional.ofNullable(handleVo.getReason()).map(RejectReasonEnum::getDescribe).orElse(RejectReasonEnum.OTHER.getDescribe());
    }


}

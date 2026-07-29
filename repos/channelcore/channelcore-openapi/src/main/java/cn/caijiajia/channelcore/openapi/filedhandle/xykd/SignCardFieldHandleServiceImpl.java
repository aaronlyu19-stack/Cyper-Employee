package cn.caijiajia.channelcore.openapi.filedhandle.xykd;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.SignCardFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.enums.VcodeTemplateEnum;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * <pre>
 * 小赢快贷绑卡签约字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service("xykdSignCardFieldHandleServiceImpl")
public class SignCardFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Resource
    private IVcodeService vcodeService;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.SIGNING_CARD.name();
    }

    @Override
    public String channel() {
        return SystemConstant.XYKD_ROUTENAME;
    }

    /**
     * 根据seqNo获取绑卡流水号
     *
     * @param handleVo
     * @return
     */
    public String requestNoBySeqNo(SignCardFieldHandleVo handleVo) {
        final BindCard bindCard = getBindCard(handleVo);
        return bindCard.getSerial();
    }

    /**
     * 根据seqNo获取银行卡号
     *
     * @param handleVo
     * @return
     */
    public String bindCardNoBySeqNo(SignCardFieldHandleVo handleVo) {
        final BindCard bindCard = getBindCard(handleVo);
        return bindCard.getBankCardNo();
    }

    private BindCard getBindCard(SignCardFieldHandleVo handleVo) {
        final String seqNo = handleVo.getSeqNo();
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(seqNo), () -> new ParamCheckException("bindCardNo Illegal"));
        Vcode vcode = vcodeService.getLastVcode(seqNo, VcodeTemplateEnum.BIND_DEBIT.name(), ParameterThreadLocal.getRequestChannel());
        PreconditionUtil.checkArgument(vcode != null, () -> new ParamCheckException("bindCardNo Illegal"));
        final String bindCardId = vcode.getBindCardId();
        return bindCardWrapMapper.selectByPrimaryKey(Long.valueOf(bindCardId));
    }

}

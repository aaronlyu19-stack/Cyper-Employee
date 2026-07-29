package cn.caijiajia.channelcore.openapi.filedhandle.dxm;

import cn.caijiajia.channelcore.config.constants.FiledHandleTypeEnum;
import cn.caijiajia.channelcore.config.service.difference.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.config.service.handle.item.QueryCardFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmBankCode;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * <pre>
 * 小赢快贷卡列表查询字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/12
 */
@Service
public class DxmQueryCardFieldHandleServiceImpl implements IFieldHandleDifferenceService {

    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;
    @Autowired
    private BindCardWrapMapper bindCardWrapMapper;

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.QUERY_CARD.name();
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }

    public String queryCuidByIdNo(QueryCardFieldHandleVo handleVo){
        if(StringUtils.isBlank(handleVo.getIdNo())){
            return null;
        }
        // 常规根据进件用户信息查询cuid
        UserInfo userMd5AndChannel = userInfoWrapMapper.getUserMd5AndChannel(SystemConstant.DXM_ROUTENAME, MD5Util.md5Hex(handleVo.getIdNo()));
        if (userMd5AndChannel != null) {
            return userMd5AndChannel.getCuid();
        }
        // 预借款场景根据绑卡信息查询cuid
        final BindCard bindCard = bindCardWrapMapper.findOneByChannelAndIdNo(SystemConstant.DXM_ROUTENAME, handleVo.getIdNo());
        if (bindCard != null) {
            return bindCard.getCuid();
        }
        return handleVo.getIdNo();
    }

    public String getBankCodeFromInnerCode(QueryCardFieldHandleVo handleVo){
        return DxmBankCode.codeFromInnerCode(handleVo.getBankCode());
    }

}

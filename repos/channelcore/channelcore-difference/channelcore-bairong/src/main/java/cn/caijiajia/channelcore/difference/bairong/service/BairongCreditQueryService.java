package cn.caijiajia.channelcore.difference.bairong.service;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * <pre>
 * 百融云创授信查询服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/2/6
 */
@Service
public class BairongCreditQueryService {

    @Resource
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private BlockCodeFeignClient blockCodeFeignClient;

    /**
     * 根据lawId查询用户授信提交的applyInfo
     *
     * @param lawId
     * @return
     */
    public Integer queryAgentIdByLawId(String lawId) {
        if (StringUtils.isBlank(lawId)) {
            return null;
        }
        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogByLawId(lawId);
        if (userApplyLog != null && StringUtils.isNotBlank(userApplyLog.getApplyInfo())) {
            final String applyInfo = userApplyLog.getApplyInfo();
            final JSONObject applyInfoObj = JSONObject.parseObject(applyInfo);
            final JSONObject channelParams = applyInfoObj.getJSONObject("channelParams");
            if (channelParams != null) {
                return channelParams.getInteger(BairongSystemConstant.API_APPEND_AUDIT_BRYC_AGENT_ID);
            }
        }
        return null;
    }

    /**
     * 根据lawId查询用户授信提交的applyInfo
     *
     * @param applyId
     * @return
     */
    public Integer queryAgentIdByApplyId(String applyId) {
        if (StringUtils.isBlank(applyId)) {
            return null;
        }
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(applyId, BairongSystemConstant.RouteName_Code);
        if (userApply != null && StringUtils.isNotBlank(userApply.getLawid())) {
            return this.queryAgentIdByLawId(userApply.getLawid());
        }
        return null;
    }

    public Long blockExpireDate(String uid){
        List<BlockCodeQueryResp> blockCodeQueryResps = blockCodeFeignClient.listBlockCodes(uid,null,null);
        if(CollectionUtils.isNotEmpty(blockCodeQueryResps)){
            BlockCodeQueryResp blockCodeQueryResp = blockCodeQueryResps.stream()
                    .filter(e -> Objects.nonNull(e.getExpireDate()))
                    .max(Comparator.comparing(BlockCodeQueryResp::getExpireDate))
                    .orElse(null);
            if(Objects.nonNull(blockCodeQueryResp)){
                return blockCodeQueryResp.getExpireDate().getTime();
            }
        }
        return null;
    }
}

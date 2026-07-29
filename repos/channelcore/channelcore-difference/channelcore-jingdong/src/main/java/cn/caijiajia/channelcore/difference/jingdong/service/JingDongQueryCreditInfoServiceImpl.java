package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.difference.jingdong.entity.mqdto.JingdongQueryCreditInfoBo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.credit.JingdongQueryCreditInfo;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.dict.ApiDictService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import java.util.Objects;

import static cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant.RouteName_Code;

/**
 * <pre>
 * 京东查询授信信息
 * </pre>
 *
 * @author xiayu
 * @date 2024/6/20
 */
@Slf4j
@Service
public class JingDongQueryCreditInfoServiceImpl {

    @Resource
    private CommonService commonService;

    public String channel() {
        return RouteName_Code;
    }

    /**
     * 查询授信信息
     * @param userId userId
     * @param applyNo applyNo
     */
    public JingdongQueryCreditInfo queryCreditInfo(String userId, String applyNo) {
        //调额通知第三方
        JingdongQueryCreditInfoBo notify = JingdongQueryCreditInfoBo.builder()
                .applyNo(applyNo)
                .userId(userId)
                .build();
        String resultStr = commonService.egressPost(channel(), "creditInfoQuery", notify, String.class);
        log.info("京东借钱回查联系人信息，userId[{}], applyNo[{}]，jingdongResponseBody[{}]", userId, applyNo, resultStr);
        JingdongQueryCreditInfo creditInfo = JSONPath.read(resultStr, "$.bizInfo", JingdongQueryCreditInfo.class);
        log.info("京东借钱回查联系人信息，userId[{}], applyNo[{}]，creditInfo[{}]", userId, applyNo, JSON.toJSONString(creditInfo));
        return creditInfo;
    }
}
